package com.example.shopping.controller;

import com.example.shopping.common.Result;
import com.example.shopping.entity.Address;
import com.example.shopping.entity.Order;
import com.example.shopping.entity.OrderItem;
import com.example.shopping.entity.User;
import com.example.shopping.service.AddressService;
import com.example.shopping.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AddressService addressService;

    /**
     * 订单列表
     */
    @GetMapping("/list")
    @ResponseBody
    public Result<List<Order>> list(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        List<Order> list = orderService.findByUserId(user.getId());
        return Result.success(list);
    }

    /**
     * 订单详情
     */
    @GetMapping("/{id}")
    @ResponseBody
    public Result<Order> getById(@PathVariable Long id) {
        Order order = orderService.findById(id);
        return Result.success(order);
    }

    /**
     * 订单商品明细
     */
    @GetMapping("/{id}/items")
    @ResponseBody
    public Result<List<OrderItem>> getItems(@PathVariable Long id) {
        List<OrderItem> items = orderService.findItemsByOrderId(id);
        return Result.success(items);
    }

    /**
     * 创建订单
     */
    @PostMapping("/create")
    @ResponseBody
    public Result<Order> create(@RequestParam Long addressId,
                         HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        Order order = orderService.create(user.getId(), addressId);
        return Result.success(order);
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay")
    @ResponseBody
    public Result<Void> pay(@RequestParam Long orderId,
                         HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        orderService.pay(orderId, user.getId());
        return Result.success("支付成功", null);
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel")
    @ResponseBody
    public Result<Void> cancel(@RequestParam Long orderId,
                            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        orderService.cancel(orderId, user.getId());
        return Result.success("取消成功", null);
    }

    // ===== 地址管理 =====

    /**
     * 地址列表
     */
    @GetMapping("/address/list")
    @ResponseBody
    public Result<List<Address>> addressList(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        List<Address> list = addressService.findByUserId(user.getId());
        return Result.success(list);
    }

    /**
     * 新增地址
     */
    @PostMapping("/address/save")
    @ResponseBody
    public Result<Void> saveAddress(@RequestBody Address address,
                                HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        address.setUserId(user.getId());
        addressService.save(address);
        return Result.success("保存成功", null);
    }

    /**
     * 删除地址
     */
    @PostMapping("/address/remove")
    @ResponseBody
    public Result<Void> removeAddress(@RequestParam Long id) {
        addressService.removeById(id);
        return Result.success("删除成功", null);
    }
}