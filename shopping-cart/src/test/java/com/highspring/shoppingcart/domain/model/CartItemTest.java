package com.highspring.shoppingcart.domain.model;

import com.highspring.shoppingcart.domain.enums.Category;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CartItem Tests")
class CartItemTest {

    @Test
    @DisplayName("Should calculate item total correctly")
    void shouldCalculateItemTotal() {
        CartItem item = CartItem.builder()
                .name("Laptop")
                .price(new BigDecimal("999.99"))
                .quantity(2)
                .category(Category.ELECTRONICS)
                .build();

        BigDecimal expectedTotal = new BigDecimal("1999.98");
        assertEquals(expectedTotal, item.getItemTotal());
    }

    @Test
    @DisplayName("Should calculate discount amount based on category")
    void shouldCalculateDiscountAmount() {
        CartItem item = CartItem.builder()
                .name("T-Shirt")
                .price(new BigDecimal("29.99"))
                .quantity(3)
                .category(Category.CLOTHING) // 15% discount
                .build();

        BigDecimal itemTotal = new BigDecimal("89.97");
        BigDecimal expectedDiscount = new BigDecimal("13.50"); // 15% of 89.97

        assertEquals(itemTotal, item.getItemTotal());
        assertEquals(expectedDiscount, item.getDiscountAmount());
    }

    @Test
    @DisplayName("Should calculate discounted total correctly")
    void shouldCalculateDiscountedTotal() {
        CartItem item = CartItem.builder()
                .name("Book")
                .price(new BigDecimal("19.99"))
                .quantity(2)
                .category(Category.BOOKS) // 12% discount
                .build();

        BigDecimal itemTotal = new BigDecimal("39.98");
        BigDecimal discount = new BigDecimal("4.80"); // 12% of 39.98
        BigDecimal expectedDiscountedTotal = new BigDecimal("35.18");

        assertEquals(itemTotal, item.getItemTotal());
        assertEquals(discount, item.getDiscountAmount());
        assertEquals(expectedDiscountedTotal, item.getDiscountedTotal());
    }

    @Test
    @DisplayName("Should handle single quantity item")
    void shouldHandleSingleQuantity() {
        CartItem item = CartItem.builder()
                .name("Toy")
                .price(new BigDecimal("15.50"))
                .quantity(1)
                .category(Category.TOYS) // 8% discount
                .build();

        assertEquals(new BigDecimal("15.50"), item.getItemTotal());
        assertEquals(new BigDecimal("1.24"), item.getDiscountAmount());
        assertEquals(new BigDecimal("14.26"), item.getDiscountedTotal());
    }
}