package com.highspring.shoppingcart.service.calculator;

import com.highspring.shoppingcart.domain.enums.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CategoryDiscountCalculator Tests")
class CategoryDiscountCalculatorTest {

    private CategoryDiscountCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new CategoryDiscountCalculator();
    }

    @Test
    @DisplayName("Should calculate discount correctly for Electronics")
    void shouldCalculateDiscountForElectronics() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal expectedDiscount = new BigDecimal("10.00"); // 10% of 100
        
        BigDecimal actualDiscount = calculator.calculateDiscount(amount, Category.ELECTRONICS);
        
        assertEquals(expectedDiscount, actualDiscount);
    }

    @Test
    @DisplayName("Should calculate discount correctly for Clothing")
    void shouldCalculateDiscountForClothing() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal expectedDiscount = new BigDecimal("15.00"); // 15% of 100
        
        BigDecimal actualDiscount = calculator.calculateDiscount(amount, Category.CLOTHING);
        
        assertEquals(expectedDiscount, actualDiscount);
    }

    @ParameterizedTest
    @EnumSource(Category.class)
    @DisplayName("Should calculate discount for all categories")
    void shouldCalculateDiscountForAllCategories(Category category) {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal expectedDiscount = BigDecimal.valueOf(category.getDiscountPercentage()).setScale(2, RoundingMode.HALF_UP);
        
        BigDecimal actualDiscount = calculator.calculateDiscount(amount, category);
        
        assertEquals(expectedDiscount, actualDiscount);
        assertTrue(actualDiscount.compareTo(BigDecimal.ZERO) >= 0);
        assertEquals(2, actualDiscount.scale());
    }

    @Test
    @DisplayName("Should return zero discount for null amount")
    void shouldReturnZeroForNullAmount() {
        BigDecimal discount = calculator.calculateDiscount(null, Category.ELECTRONICS);
        assertEquals(BigDecimal.ZERO, discount);
    }

    @Test
    @DisplayName("Should return zero discount for null category")
    void shouldReturnZeroForNullCategory() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal discount = calculator.calculateDiscount(amount, null);
        assertEquals(BigDecimal.ZERO, discount);
    }

    @Test
    @DisplayName("Should return zero discount for zero amount")
    void shouldReturnZeroForZeroAmount() {
        BigDecimal discount = calculator.calculateDiscount(BigDecimal.ZERO, Category.ELECTRONICS);
        assertEquals(BigDecimal.ZERO, discount);
    }

    @Test
    @DisplayName("Should return zero discount for negative amount")
    void shouldReturnZeroForNegativeAmount() {
        BigDecimal negativeAmount = new BigDecimal("-50.00");
        BigDecimal discount = calculator.calculateDiscount(negativeAmount, Category.ELECTRONICS);
        assertEquals(BigDecimal.ZERO, discount);
    }

    @ParameterizedTest
    @EnumSource(Category.class)
    @DisplayName("Should return correct discount percentage for all categories")
    void shouldReturnCorrectDiscountPercentage(Category category) {
        BigDecimal expectedPercentage = BigDecimal.valueOf(category.getDiscountPercentage());
        BigDecimal actualPercentage = calculator.getDiscountPercentage(category);
        
        assertEquals(expectedPercentage, actualPercentage);
    }

    @Test
    @DisplayName("Should return zero percentage for null category")
    void shouldReturnZeroPercentageForNullCategory() {
        BigDecimal percentage = calculator.getDiscountPercentage(null);
        assertEquals(BigDecimal.ZERO, percentage);
    }

    @Test
    @DisplayName("Should handle decimal amounts correctly")
    void shouldHandleDecimalAmountsCorrectly() {
        BigDecimal amount = new BigDecimal("123.45");
        BigDecimal expectedDiscount = new BigDecimal("12.35"); // 10% of 123.45 rounded
        
        BigDecimal actualDiscount = calculator.calculateDiscount(amount, Category.ELECTRONICS);
        
        assertEquals(expectedDiscount, actualDiscount);
    }
}