package com.highspring.shoppingcart.controller;

import com.highspring.shoppingcart.domain.enums.Category;
import com.highspring.shoppingcart.domain.model.Cart;
import com.highspring.shoppingcart.domain.model.CartItem;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest(properties = {
    "spring.cloud.config.enabled=false",
    "spring.config.import=optional:configserver:"
})
@AutoConfigureMockMvc
@DisplayName("CartController Integration Tests")
class CartControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should calculate cart total successfully")
    void shouldCalculateCartTotal() throws Exception {
        List<CartItem> items = Arrays.asList(
                CartItem.builder()
                        .name("Gaming Laptop")
                        .price(new BigDecimal("1500.00"))
                        .quantity(1)
                        .category(Category.ELECTRONICS)
                        .build(),
                CartItem.builder()
                        .name("Programming Book")
                        .price(new BigDecimal("45.99"))
                        .quantity(2)
                        .category(Category.BOOKS)
                        .build()
        );

        Cart cart = Cart.builder().items(items).build();
        String jsonRequest = objectMapper.writeValueAsString(cart);

        mockMvc.perform(post("/api/cart/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.originalSubtotal", notNullValue()))
                .andExpect(jsonPath("$.totalDiscount", notNullValue()))
                .andExpect(jsonPath("$.discountedSubtotal", notNullValue()))
                .andExpect(jsonPath("$.salesTaxAmount", notNullValue()))
                .andExpect(jsonPath("$.totalCost", notNullValue()))
                .andExpect(jsonPath("$.salesTaxRate", is(8.5)));
    }

    @Test
    @DisplayName("Should validate empty cart")
    void shouldValidateEmptyCart() throws Exception {
        Cart emptyCart = Cart.builder().items(Arrays.asList()).build();
        String jsonRequest = objectMapper.writeValueAsString(emptyCart);

        mockMvc.perform(post("/api/cart/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should validate cart item fields")
    void shouldValidateCartItemFields() throws Exception {
        List<CartItem> invalidItems = Arrays.asList(
                CartItem.builder()
                        .name("")  // Invalid: empty name
                        .price(new BigDecimal("-10.00"))  // Invalid: negative price
                        .quantity(0)  // Invalid: zero quantity
                        .build()  // Invalid: null category
        );

        Cart invalidCart = Cart.builder().items(invalidItems).build();
        String jsonRequest = objectMapper.writeValueAsString(invalidCart);

        mockMvc.perform(post("/api/cart/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle all categories correctly")
    void shouldHandleAllCategories() throws Exception {
        List<CartItem> items = Arrays.asList(
                CartItem.builder()
                        .name("Laptop")
                        .price(new BigDecimal("1000.00"))
                        .quantity(1)
                        .category(Category.ELECTRONICS)
                        .build(),
                CartItem.builder()
                        .name("T-Shirt")
                        .price(new BigDecimal("25.00"))
                        .quantity(1)
                        .category(Category.CLOTHING)
                        .build(),
                CartItem.builder()
                        .name("Bread")
                        .price(new BigDecimal("3.50"))
                        .quantity(1)
                        .category(Category.GROCERIES)
                        .build(),
                CartItem.builder()
                        .name("Novel")
                        .price(new BigDecimal("15.99"))
                        .quantity(1)
                        .category(Category.BOOKS)
                        .build(),
                CartItem.builder()
                        .name("Board Game")
                        .price(new BigDecimal("35.00"))
                        .quantity(1)
                        .category(Category.TOYS)
                        .build()
        );

        Cart cart = Cart.builder().items(items).build();
        String jsonRequest = objectMapper.writeValueAsString(cart);

        mockMvc.perform(post("/api/cart/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(5)))
                .andExpect(jsonPath("$.items[0].discountPercentage", is(10.0))) // Electronics
                .andExpect(jsonPath("$.items[1].discountPercentage", is(15.0))) // Clothing
                .andExpect(jsonPath("$.items[2].discountPercentage", is(5.0)))  // Groceries
                .andExpect(jsonPath("$.items[3].discountPercentage", is(12.0))) // Books
                .andExpect(jsonPath("$.items[4].discountPercentage", is(8.0)));  // Toys
    }
}