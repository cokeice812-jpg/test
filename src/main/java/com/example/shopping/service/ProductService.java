package com.example.shopping.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.shopping.common.BusinessException;
import com.example.shopping.entity.Category;
import com.example.shopping.entity.Product;
import com.example.shopping.mapper.CategoryMapper;
import com.example.shopping.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    public Product findById(Long id) {
        return productMapper.selectById(id);
    }

    public List<Product> list() {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1).orderByDesc(Product::getCreateTime);
        return productMapper.selectList(wrapper);
    }

    public List<Product> listByCategory(Long categoryId) {
        return productMapper.findByCategoryId(categoryId);
    }

    public Page<Product> page(int pageNum, int pageSize, String keyword, Long categoryId) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }

        wrapper.orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(page, wrapper);
    }

    public List<Category> listCategory() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1).orderByAsc(Category::getSort);
        return categoryMapper.selectList(wrapper);
    }

    public void save(Product product) {
        if (product == null) {
            throw new BusinessException("商品信息不能为空");
        }
        product.setStatus(1);
        product.setSales(0);
        product.setCreateTime(new Date());
        productMapper.insert(product);
    }

    public void update(Product product) {
        product.setUpdateTime(new Date());
        productMapper.updateById(product);
    }

    public void updateStock(Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }
        product.setStock(product.getStock() - quantity);
        product.setSales(product.getSales() + quantity);
        product.setUpdateTime(new Date());
        productMapper.updateById(product);
    }
}