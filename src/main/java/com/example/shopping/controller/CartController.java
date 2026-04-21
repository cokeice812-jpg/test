package com.example.shopping.controller;

import com.example.shopping.common.Result;
import com.example.shopping.entity.Cart;
import com.example.shopping.entity.Product;
import com.example.shopping.entity.User;
import com.example.shopping.service.CartService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 获取购物车列表
     */
    @GetMapping("/list")
    @ResponseBody
    public Result<List<Product>> list(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        List<Product> list = cartService.findCartProducts(user.getId());
        return Result.success(list);
    }

    /**
     * 添加到购物车
     */
    @PostMapping("/add")
    @ResponseBody
    public Result<Void> add(@RequestParam Long productId,
                         @RequestParam(defaultValue = "1") Integer quantity,
                         HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        cartService.add(user.getId(), productId, quantity);
        return Result.success("添加成功", null);
    }

    /**
     * 修改数量
     */
    @PostMapping("/update")
    @ResponseBody
    public Result<Void> update(@RequestParam Long productId,
                           @RequestParam Integer quantity,
                           HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        cartService.updateQuantity(user.getId(), productId, quantity);
        return Result.success("更新成功", null);
    }

    /**
     * 删除商品
     */
    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam Long productId,
                         HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        cartService.remove(user.getId(), productId);
        return Result.success("删除成功", null);
    }

    /**
     * 清空购物车
     */
    @PostMapping("/clear")
    @ResponseBody
    public Result<Void> clear(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }
        cartService.clear(user.getId());
        return Result.success("清空成功", null);
    }
}