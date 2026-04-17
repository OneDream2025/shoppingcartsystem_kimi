package com.shoppingcart.controller;

import com.shoppingcart.dto.CategoryDTO;
import com.shoppingcart.service.CategoryService;
import com.shoppingcart.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/tree")
    public Result<List<CategoryDTO>> tree() {
        return Result.success(categoryService.getCategoryTree());
    }

    @GetMapping("/level/{level}")
    public Result<List<CategoryDTO>> getByLevel(@PathVariable Integer level) {
        return Result.success(categoryService.getCategoriesByLevel(level));
    }

    @GetMapping("/children/{parentId}")
    public Result<List<CategoryDTO>> getChildren(@PathVariable Long parentId) {
        return Result.success(categoryService.getSubCategories(parentId));
    }
}
