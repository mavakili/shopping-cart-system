package com.highspring.shoppingcart.controller;

import com.highspring.shoppingcart.domain.enums.Category;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@WebMvcTest(CategoryController.class)
@DisplayName("CategoryController Tests")
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Should return all categories with discount percentages")
    void shouldReturnAllCategories() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$", hasSize(Category.values().length)))
                .andExpect(jsonPath("$[*].code", containsInAnyOrder("ELECTRONICS", "CLOTHING", "GROCERIES", "BOOKS", "TOYS")))
                .andExpect(jsonPath("$[*].displayName", containsInAnyOrder("Electronics", "Clothing", "Groceries", "Books", "Toys")))
                .andExpect(jsonPath("$[*].discountPercentage", containsInAnyOrder(10.0, 15.0, 5.0, 12.0, 8.0)));
    }

    @Test
    @DisplayName("Should include CORS headers")
    void shouldIncludeCorsHeaders() throws Exception {
        mockMvc.perform(get("/api/categories")
                .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "*"));
    }

    @Test
    @DisplayName("Should return proper JSON structure for each category")
    void shouldReturnProperJsonStructure() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code", notNullValue()))
                .andExpect(jsonPath("$[0].displayName", notNullValue()))
                .andExpect(jsonPath("$[0].discountPercentage", notNullValue()))
                .andExpect(jsonPath("$[0].discountPercentage", instanceOf(Number.class)));
    }
}