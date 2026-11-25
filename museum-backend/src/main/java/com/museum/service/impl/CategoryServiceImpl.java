package com.museum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.museum.entity.Category;
import com.museum.mapper.CategoryMapper;
import com.museum.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> getCategoryTree() {
        List<Category> allCategories = this.list();
        return allCategories.stream()
                .filter(category -> category.getParentId() == null || category.getParentId() == 0)
                .map(category -> buildCategoryTree(category, allCategories))
                .collect(Collectors.toList());
    }

    @Override
    public Page<Category> getCategoryPage(Long current, Long size, String keyword) {
        Page<Category> page = new Page<>(current, size);
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Category::getCategoryName, keyword);
        }
        
        wrapper.orderByAsc(Category::getSortOrder);
        wrapper.orderByDesc(Category::getCreateTime);
        return this.page(page, wrapper);
    }

    private Category buildCategoryTree(Category category, List<Category> allCategories) {
        List<Category> children = allCategories.stream()
                .filter(c -> category.getId().equals(c.getParentId()))
                .map(c -> buildCategoryTree(c, allCategories))
                .collect(Collectors.toList());
        // 这里可以设置children属性，如果需要的话
        return category;
    }
}








