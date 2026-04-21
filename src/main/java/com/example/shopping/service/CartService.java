package com.example.shopping.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.shopping.common.BusinessException;
import com.example.shopping.entity.Cart;
import com.example.shopping.entity.Product;
import com.example.shopping.mapper.CartMapper;
import com.example.shopping.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    public List<Cart> findByUserId(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        return cartMapper.selectList(wrapper);
    }

    /**
     * 获取购物车商品详情
     */
    public List<Product> findCartProducts(Long userId) {
        List<Cart> carts = findByUserId(userId);
        return carts.stream()
                .map(cart -> {
                    Product product = productMapper.selectById(cart.getProductId());
                    product.setStock(cart.getQuantity()); // 临时借用stock字段存储购物车数量
                    return product;
                })
                .toList();
    }

    public void add(Long userId, Long productId, Integer quantity) {
        // 检查商品是否存在
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStatus() == 0) {
            throw new BusinessException("商品已下架");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }

        // 检查购物车是否已存在该商品
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getProductId, productId);
        Cart existCart = cartMapper.selectOne(wrapper);

        if (existCart != null) {
            // 累加数量
            existCart.setQuantity(existCart.getQuantity() + quantity);
            existCart.setUpdateTime(new Date());
            cartMapper.updateById(existCart);
        } else {
            // 新增
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cart.setCreateTime(new Date());
            cartMapper.insert(cart);
        }
    }

    public void updateQuantity(Long userId, Long productId, Integer quantity) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getProductId, productId);
        Cart cart = cartMapper.selectOne(wrapper);

        if (cart == null) {
            throw new BusinessException("购物车商品不存在");
        }

        if (quantity <= 0) {
            cartMapper.deleteById(cart.getId());
        } else {
            cart.setQuantity(quantity);
            cart.setUpdateTime(new Date());
            cartMapper.updateById(cart);
        }
    }

    @Transactional
    public void remove(Long userId, Long productId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getProductId, productId);
        cartMapper.delete(wrapper);
    }

    @Transactional
    public void clear(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        cartMapper.delete(wrapper);
    }
}