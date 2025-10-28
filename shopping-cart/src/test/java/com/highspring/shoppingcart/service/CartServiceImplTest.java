package com.highspring.shoppingcart.service;

import com.highspring.shoppingcart.domain.enums.Category;
import com.highspring.shoppingcart.domain.model.Cart;
import com.highspring.shoppingcart.domain.model.CartItem;
import com.highspring.shoppingcart.dto.CartSummary;
import com.highspring.shoppingcart.service.calculator.DiscountCalculator;
import com.highspring.shoppingcart.service.calculator.TaxCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartService Tests")
class CartServiceImplTest {

    @Mock
    private TaxCalculator taxCalculator;

    @Mock
    private DiscountCalculator discountCalculator;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart testCart;

    @BeforeEach
    void setUp() {
        List<CartItem> items = Arrays.asList(
                CartItem.builder()
                        .name("Laptop")
                        .price(new BigDecimal("1000.00"))
                        .quantity(1)
                        .category(Category.ELECTRONICS)
                        .build(),
                CartItem.builder()
                        .name("Shirt")
                        .price(new BigDecimal("50.00"))
                        .quantity(2)
                        .category(Category.CLOTHING)
                        .build()
        );

        testCart = Cart.builder().items(items).build();
    }

    @Test
    @DisplayName("Should calculate cart summary with correct values")
    void shouldCalculateCartSummary() {
        // Setup mocks
        when(taxCalculator.calculateTax(any(BigDecimal.class)))
                .thenReturn(new BigDecimal("85.00")); // 8.5% of 1000
        when(taxCalculator.getTaxRate())
                .thenReturn(new BigDecimal("0.085"));
        when(discountCalculator.getDiscountPercentage(Category.ELECTRONICS))
                .thenReturn(new BigDecimal("10.0"));
        when(discountCalculator.getDiscountPercentage(Category.CLOTHING))
                .thenReturn(new BigDecimal("15.0"));

        // Execute
        CartSummary summary = cartService.calculateCartTotal(testCart);

        // Verify
        assertNotNull(summary);
        assertEquals(2, summary.getItems().size());
        assertNotNull(summary.getOriginalSubtotal());
        assertNotNull(summary.getTotalDiscount());
        assertNotNull(summary.getDiscountedSubtotal());
        assertNotNull(summary.getSalesTaxAmount());
        assertNotNull(summary.getTotalCost());
        assertEquals(new BigDecimal("8.500"), summary.getSalesTaxRate().setScale(3, RoundingMode.HALF_UP));

        // Verify interactions
        verify(taxCalculator, times(1)).calculateTax(any(BigDecimal.class));
        verify(taxCalculator, times(1)).getTaxRate();
        verify(discountCalculator, times(2)).getDiscountPercentage(any(Category.class));
    }

    @Test
    @DisplayName("Should create correct item summaries")
    void shouldCreateCorrectItemSummaries() {
        // Setup mocks
        when(taxCalculator.calculateTax(any(BigDecimal.class)))
                .thenReturn(new BigDecimal("85.00"));
        when(taxCalculator.getTaxRate())
                .thenReturn(new BigDecimal("0.085"));
        when(discountCalculator.getDiscountPercentage(any(Category.class)))
                .thenReturn(new BigDecimal("10.0"));

        // Execute
        CartSummary summary = cartService.calculateCartTotal(testCart);

        // Verify item summaries
        CartSummary.ItemSummary laptopSummary = summary.getItems().get(0);
        assertEquals("Laptop", laptopSummary.getName());
        assertEquals("Electronics", laptopSummary.getCategory());
        assertEquals(new BigDecimal("1000.00"), laptopSummary.getPrice());
        assertEquals(1, laptopSummary.getQuantity());

        CartSummary.ItemSummary shirtSummary = summary.getItems().get(1);
        assertEquals("Shirt", shirtSummary.getName());
        assertEquals("Clothing", shirtSummary.getCategory());
        assertEquals(new BigDecimal("50.00"), shirtSummary.getPrice());
        assertEquals(2, shirtSummary.getQuantity());
    }

    @Test
    @DisplayName("Should handle empty cart")
    void shouldHandleEmptyCart() {
        Cart emptyCart = Cart.builder().items(Arrays.asList()).build();

        when(taxCalculator.calculateTax(any(BigDecimal.class)))
                .thenReturn(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        when(taxCalculator.getTaxRate())
                .thenReturn(new BigDecimal("0.085"));

        CartSummary summary = cartService.calculateCartTotal(emptyCart);

        assertNotNull(summary);
        assertTrue(summary.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO.setScale(2), summary.getTotalCost());
    }

    @Test
    @DisplayName("Should handle single item cart")
    void shouldHandleSingleItemCart() {
        CartItem singleItem = CartItem.builder()
                .name("Book")
                .price(new BigDecimal("19.99"))
                .quantity(1)
                .category(Category.BOOKS)
                .build();

        Cart singleItemCart = Cart.builder()
                .items(Arrays.asList(singleItem))
                .build();

        when(taxCalculator.calculateTax(any(BigDecimal.class)))
                .thenReturn(new BigDecimal("1.50"));
        when(taxCalculator.getTaxRate())
                .thenReturn(new BigDecimal("0.085"));
        when(discountCalculator.getDiscountPercentage(Category.BOOKS))
                .thenReturn(new BigDecimal("12.0"));

        CartSummary summary = cartService.calculateCartTotal(singleItemCart);

        assertNotNull(summary);
        assertEquals(1, summary.getItems().size());
        assertEquals("Book", summary.getItems().get(0).getName());
    }
}