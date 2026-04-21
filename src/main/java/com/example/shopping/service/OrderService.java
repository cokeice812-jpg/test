package com.example.shopping.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.shopping.common.BusinessException;
import com.example.shopping.entity.*;
import com.example.shopping.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final CartService cartService;

    public Order findById(Long id) {
        return orderMapper.selectById(id);
    }

    public List<Order> findByUserId(Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId).orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    public List<OrderItem> findItemsByOrderId(Long orderId) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        return orderItemMapper.selectList(wrapper);
    }

    /**
     * 创建订单
     */
    @Transactional
    public Order create(Long userId, Long addressId) {
        // 获取购物车商品
        List<Cart> carts = cartService.findByUserId(userId);
        if (carts == null || carts.isEmpty()) {
            throw new BusinessException("购物车为空");
        }

        // 计算总金额并检查库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null || product.getStatus() == 0) {
                throw new BusinessException("商品 " + product.getName() + " 已下架");
            }
            if (product.getStock() < cart.getQuantity()) {
                throw new BusinessException("商品 " + product.getName() + " 库存不足");
            }
            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
        }

        // 创建订单
        Order order = new Order();
        order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        order.setUserId(userId);
        order.setAddressId(addressId);
        order.setTotalAmount(totalAmount);
        order.setStatus(1); // 待支付
        order.setCreateTime(new Date());
        orderMapper.insert(order);

        // 创建订单明细
        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductPrice(product.getPrice());
            item.setQuantity(cart.getQuantity());
            item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
            item.setCreateTime(new Date());
            orderItemMapper.insert(item);

            // 扣减库存
            product.setStock(product.getStock() - cart.getQuantity());
            product.setSales(product.getSales() + cart.getQuantity());
            productMapper.updateById(product);
        }

        // 清空购物车
        cartService.clear(userId);

        return order;
    }

    /**
     * 支付订单（模拟）
     */
    public void pay(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("订单状态不正确");
        }

        order.setStatus(2); // 已支付
        order.setPayTime(new Date());
        order.setUpdateTime(new Date());
        orderMapper.updateById(order);
    }

    /**
     * 取消订单
     */
    @Transactional
    public void cancel(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("订单状态不允许取消");
        }

        // 恢复库存
        List<OrderItem> items = findItemsByOrderId(orderId);
        for (OrderItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            product.setStock(product.getStock() + item.getQuantity());
            product.setSales(product.getSales() - item.getQuantity());
            productMapper.updateById(product);
        }

        order.setStatus(5); // 已取消
        order.setUpdateTime(new Date());
        orderMapper.updateById(order);
    }
}