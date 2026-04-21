package com.example.shopping.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.shopping.common.Result;
import com.example.shopping.entity.Category;
import com.example.shopping.entity.Product;
import com.example.shopping.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 商品列表
     */
    @GetMapping("/list")
    @ResponseBody
    public Result<List<Product>> list() {
        List<Product> list = productService.list();
        return Result.success(list);
    }

    /**
     * 分类下商品列表
     */
    @GetMapping("/list/{categoryId}")
    @ResponseBody
    public Result<List<Product>> listByCategory(@PathVariable Long categoryId) {
        List<Product> list = productService.listByCategory(categoryId);
        return Result.success(list);
    }

    /**
     * 商品分页
     */
    @GetMapping("/page")
    @ResponseBody
    public Result<Page<Product>> page(@RequestParam(defaultValue = "1") int pageNum,
                                  @RequestParam(defaultValue = "12") int pageSize,
                                  @RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) Long categoryId) {
        Page<Product> page = productService.page(pageNum, pageSize, keyword, categoryId);
        return Result.success(page);
    }

    /**
     * 商品详情
     */
    @GetMapping("/{id}")
    @ResponseBody
    public Result<Product> getById(@PathVariable Long id) {
        Product product = productService.findById(id);
        return Result.success(product);
    }

    /**
     * 分类列表
     */
    @GetMapping("/category")
    @ResponseBody
    public Result<List<Category>> listCategory() {
        List<Category> list = productService.listCategory();
        return Result.success(list);
    }
}