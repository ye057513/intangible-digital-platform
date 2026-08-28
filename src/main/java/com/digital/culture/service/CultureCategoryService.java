package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.CultureCategory;
import java.util.List;

public interface CultureCategoryService {
    Result<String> addCategory(CultureCategory category);
    Result<String> updateCategory(CultureCategory category);
    Result<String> deleteCategory(Long id);
    Result<List<CultureCategory>> getAllCategories();
    Result<List<CultureCategory>> getCategoriesByParentId(Long parentId);
    Result<CultureCategory> getCategoryById(Long id);
    Result<List<CultureCategory>> searchCategories(String name);
}
