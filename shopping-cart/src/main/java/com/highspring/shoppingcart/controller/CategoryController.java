package com.highspring.shoppingcart.controller;

import com.highspring.shoppingcart.domain.enums.Category;
import com.highspring.shoppingcart.dto.CategoryInfo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for category operations
 */
@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    /**
     * Get all available categories with their discount percentages
     */
    @GetMapping
    public ResponseEntity<List<CategoryInfo>> getCategories() {
        List<CategoryInfo> categories = Arrays.stream(Category.values())
                .map(category -> new CategoryInfo(
                        category.name(),
                        category.getDisplayName(),
                        category.getDiscountPercentage()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(categories);
    }
}