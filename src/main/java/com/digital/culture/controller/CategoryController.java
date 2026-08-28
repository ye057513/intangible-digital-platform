package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.CultureCategory;
import com.digital.culture.service.CultureCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CultureCategoryService categoryService;

    @GetMapping("/list")
    public Result<List<CultureCategory>> getAllCategories() {
        return categoryService.getAllCategories();
    }

    @GetMapping("/children")
    public Result<List<CultureCategory>> getCategoriesByParentId(@RequestParam(defaultValue = "0") Long parentId) {
        return categoryService.getCategoriesByParentId(parentId);
    }

    @GetMapping("/{id}")
    public Result<CultureCategory> getCategoryById(@PathVariable Long id) {
        return categoryService.getCategoryById(id);
    }

    @GetMapping("/search")
    public Result<List<CultureCategory>> searchCategories(@RequestParam String name) {
        return categoryService.searchCategories(name);
    }
}
