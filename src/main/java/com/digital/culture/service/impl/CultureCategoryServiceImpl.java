package com.digital.culture.service.impl;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.CultureCategory;
import com.digital.culture.mapper.CultureCategoryMapper;
import com.digital.culture.service.CultureCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CultureCategoryServiceImpl implements CultureCategoryService {

    @Autowired
    private CultureCategoryMapper categoryMapper;

    @Override
    public Result<String> addCategory(CultureCategory category) {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return Result.fail("分类名称不能为空");
        }
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getLevel() == null) {
            category.setLevel(category.getParentId() == 0 ? 1 : 2);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        categoryMapper.insert(category);
        return Result.success("新增分类成功");
    }

    @Override
    public Result<String> updateCategory(CultureCategory category) {
        if (category.getId() == null) {
            return Result.fail("分类ID不能为空");
        }
        CultureCategory existing = categoryMapper.selectById(category.getId());
        if (existing == null) {
            return Result.fail("分类不存在");
        }
        categoryMapper.update(category);
        return Result.success("更新分类成功");
    }

    @Override
    public Result<String> deleteCategory(Long id) {
        if (id == null) {
            return Result.fail("分类ID不能为空");
        }
        List<CultureCategory> children = categoryMapper.selectByParentIdAll(id);
        if (!children.isEmpty()) {
            return Result.fail("该分类下有子分类，请先删除子分类");
        }
        categoryMapper.deleteById(id);
        return Result.success("删除分类成功");
    }

    @Override
    public Result<List<CultureCategory>> getAllCategories() {
        List<CultureCategory> categories = categoryMapper.selectAll();
        return Result.success(categories);
    }

    @Override
    public Result<List<CultureCategory>> getCategoriesByParentId(Long parentId) {
        List<CultureCategory> categories = categoryMapper.selectByParentId(parentId);
        return Result.success(categories);
    }

    @Override
    public Result<CultureCategory> getCategoryById(Long id) {
        if (id == null) {
            return Result.fail("分类ID不能为空");
        }
        CultureCategory category = categoryMapper.selectById(id);
        if (category == null) {
            return Result.fail("分类不存在");
        }
        return Result.success(category);
    }

    @Override
    public Result<List<CultureCategory>> searchCategories(String name) {
        List<CultureCategory> categories = categoryMapper.selectByName(name);
        return Result.success(categories);
    }
}
