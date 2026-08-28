package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.CultureCategory;
import com.digital.culture.service.CultureCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/category")
public class AdminCategoryController {

    @Autowired
    private CultureCategoryService categoryService;

    @PostMapping("/add")
    public Result<String> addCategory(@RequestBody CultureCategory category) {
        return categoryService.addCategory(category);
    }

    @PutMapping("/update")
    public Result<String> updateCategory(@RequestBody CultureCategory category) {
        return categoryService.updateCategory(category);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteCategory(@PathVariable Long id) {
        return categoryService.deleteCategory(id);
    }

    @GetMapping("/list")
    public Result<List<CultureCategory>> getAllCategories() {
        return categoryService.getAllCategories();
    }
}
