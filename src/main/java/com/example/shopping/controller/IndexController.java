package com.example.shopping.controller;

import com.example.shopping.service.ProductService;
import com.example.shopping.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final ProductService productService;

    /**
     * 首页
     */
    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("products", productService.list());
        model.addAttribute("categories", productService.listCategory());
        return "index";
    }

    /**
     * 商品列表页
     */
    @GetMapping("/products")
    public String products(Model model, String keyword, Long categoryId) {
        model.addAttribute("products", productService.listByCategory(categoryId));
        model.addAttribute("categories", productService.listCategory());
        if (categoryId != null) {
            model.addAttribute("categoryId", categoryId);
        }
        return "product/list";
    }

    /**
     * 商品详情页
     */
    @GetMapping("/product/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        return "product/detail";
    }

    /**
     * 购物车页
     */
    @GetMapping("/cart")
    public String cart() {
        return "cart";
    }

    /**
     * 订单列表页
     */
    @GetMapping("/orders")
    public String orders() {
        return "order/list";
    }

    /**
     * 订单详情页
     */
    @GetMapping("/order/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        model.addAttribute("orderId", id);
        return "order/detail";
    }

    /**
     * 登录页
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * 注册页
     */
    @GetMapping("/register")
    public String register() {
        return "register";
    }
}