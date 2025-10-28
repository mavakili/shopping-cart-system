package com.highspring.shoppingcart.domain.model;

import com.highspring.shoppingcart.domain.enums.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cart Tests")
class CartTest {

    private Cart cart;

    @BeforeEach
    void setUp() {
        List<CartItem> items = Arrays.asList(
                CartItem.builder()
                        .name("Laptop")
                        .price(new BigDecimal("1200.00"))
                        .quantity(1)
                        .category(Category.ELECTRONICS) // 10% discount
                        .build(),
                CartItem.builder()
                        .name("T-Shirt")
                        .price(new BigDecimal("25.00"))
                        .quantity(2)
                        .category(Category.CLOTHING) // 15% discount
                        .build(),
                CartItem.builder()
                        .name("Milk")
                        .price(new BigDecimal("3.99"))
                        .quantity(3)
                        .category(Category.GROCERIES) // 5% discount
                        .build()
        );

        cart = Cart.builder().items(items).build();
    }

    @Test
    @DisplayName("Should calculate original subtotal correctly")
    void shouldCalculateOriginalSubtotal() {
        // 1200 + (25 * 2) + (3.99 * 3) = 1200 + 50 + 11.97 = 1261.97
        BigDecimal expectedSubtotal = new BigDecimal("1261.97");
        assertEquals(expectedSubtotal, cart.getOriginalSubtotal());
    }

    @Test
    @DisplayName("Should calculate total discount correctly")
    void shouldCalculateTotalDiscount() {
        // Electronics: 1200 * 0.10 = 120.00
        // Clothing: 50 * 0.15 = 7.50
        // Groceries: 11.97 * 0.05 = 0.60
        // Total: 120.00 + 7.50 + 0.60 = 128.10
        BigDecimal expectedDiscount = new BigDecimal("128.10");
        assertEquals(expectedDiscount, cart.getTotalDiscount());
    }

    @Test
    @DisplayName("Should calculate discounted subtotal correctly")
    void shouldCalculateDiscountedSubtotal() {
        // Original: 1261.97
        // Discount: 128.10
        // Discounted: 1261.97 - 128.10 = 1133.87
        BigDecimal expectedDiscountedSubtotal = new BigDecimal("1133.87");
        assertEquals(expectedDiscountedSubtotal, cart.getDiscountedSubtotal());
    }

    @Test
    @DisplayName("Should calculate sales tax correctly")
    void shouldCalculateSalesTax() {
        // Discounted subtotal: 1133.87
        // Tax (8.5%): 1133.87 * 0.085 = 96.38
        BigDecimal expectedTax = new BigDecimal("96.38");
        assertEquals(expectedTax, cart.getSalesTaxAmount());
    }

    @Test
    @DisplayName("Should calculate total cost including tax")
    void shouldCalculateTotalCost() {
        // Discounted subtotal: 1133.87
        // Tax: 96.38
        // Total: 1133.87 + 96.38 = 1230.25
        BigDecimal expectedTotal = new BigDecimal("1230.25");
        assertEquals(expectedTotal, cart.getTotalCost());
    }

    @Test
    @DisplayName("Should handle empty cart")
    void shouldHandleEmptyCart() {
        Cart emptyCart = Cart.builder().items(Arrays.asList()).build();

        assertEquals(BigDecimal.ZERO.setScale(2), emptyCart.getOriginalSubtotal());
        assertEquals(BigDecimal.ZERO.setScale(2), emptyCart.getTotalDiscount());
        assertEquals(BigDecimal.ZERO.setScale(2), emptyCart.getDiscountedSubtotal());
        assertEquals(BigDecimal.ZERO.setScale(2), emptyCart.getSalesTaxAmount());
        assertEquals(BigDecimal.ZERO.setScale(2), emptyCart.getTotalCost());
    }

    @Test
    @DisplayName("Should handle single item cart")
    void shouldHandleSingleItemCart() {
        CartItem singleItem = CartItem.builder()
                .name("Book")
                .price(new BigDecimal("29.99"))
                .quantity(1)
                .category(Category.BOOKS) // 12% discount
                .build();

        Cart singleItemCart = Cart.builder()
                .items(Arrays.asList(singleItem))
                .build();

        // Original: 29.99
        // Discount: 29.99 * 0.12 = 3.60
        // Discounted: 29.99 - 3.60 = 26.39
        // Tax: 26.39 * 0.085 = 2.24
        // Total: 26.39 + 2.24 = 28.63

        assertEquals(new BigDecimal("29.99"), singleItemCart.getOriginalSubtotal());
        assertEquals(new BigDecimal("3.60"), singleItemCart.getTotalDiscount());
        assertEquals(new BigDecimal("26.39"), singleItemCart.getDiscountedSubtotal());
        assertEquals(new BigDecimal("2.24"), singleItemCart.getSalesTaxAmount());
        assertEquals(new BigDecimal("28.63"), singleItemCart.getTotalCost());
    }
}