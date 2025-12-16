package com.gamemarket.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gamemarket.entity.Category;
import com.gamemarket.mapper.CategoryMapper;
import com.gamemarket.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务实现类
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> listCategories() {
        return this.lambdaQuery()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort)
                .list();
    }

    @Override
    public List<Category> getCategoryTree() {
        // 返回所有启用的分类，前端自行构建树结构
        return this.lambdaQuery()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort)
                .list();
    }
}

