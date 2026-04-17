package com.shoppingcart.service;

import com.shoppingcart.dto.CategoryDTO;
import com.shoppingcart.entity.Category;
import com.shoppingcart.repository.CategoryRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<CategoryDTO> getCategoryTree() {
        List<Category> allCategories = categoryRepository.selectAllActive();
        return buildCategoryTree(allCategories, 0L);
    }

    public List<CategoryDTO> getCategoriesByLevel(Integer level) {
        List<Category> categories = categoryRepository.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Category>()
                        .eq(Category::getLevel, level)
                        .eq(Category::getStatus, 1)
                        .orderByAsc(Category::getSortOrder)
        );
        
        return categories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CategoryDTO> getSubCategories(Long parentId) {
        List<Category> categories = categoryRepository.selectByParentId(parentId);
        return categories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private List<CategoryDTO> buildCategoryTree(List<Category> categories, Long parentId) {
        Map<Long, List<Category>> categoryMap = categories.stream()
                .collect(Collectors.groupingBy(Category::getParentId));
        
        return buildTreeRecursive(categoryMap, parentId);
    }

    private List<CategoryDTO> buildTreeRecursive(Map<Long, List<Category>> categoryMap, Long parentId) {
        List<Category> children = categoryMap.get(parentId);
        if (children == null) {
            return new ArrayList<>();
        }
        
        return children.stream()
                .sorted((c1, c2) -> c1.getSortOrder().compareTo(c2.getSortOrder()))
                .map(category -> {
                    CategoryDTO dto = convertToDTO(category);
                    dto.setChildren(buildTreeRecursive(categoryMap, category.getId()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        BeanUtils.copyProperties(category, dto);
        return dto;
    }

    public List<Long> getAllCategoryIds(Long categoryId) {
        List<Long> categoryIds = new ArrayList<>();
        categoryIds.add(categoryId);
        collectChildCategoryIds(categoryId, categoryIds);
        return categoryIds;
    }

    private void collectChildCategoryIds(Long parentId, List<Long> categoryIds) {
        List<Category> children = categoryRepository.selectByParentId(parentId);
        for (Category child : children) {
            categoryIds.add(child.getId());
            collectChildCategoryIds(child.getId(), categoryIds);
        }
    }
}
