package com.highspring.shoppingcart.service.calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SalesTaxCalculator Tests")
class SalesTaxCalculatorTest {

    private SalesTaxCalculator calculator;
    private static final double DEFAULT_TAX_RATE = 0.085; // 8.5%

    @BeforeEach
    void setUp() {
        calculator = new SalesTaxCalculator(DEFAULT_TAX_RATE);
    }

    @Test
    @DisplayName("Should calculate tax correctly for positive amounts")
    void shouldCalculateTaxCorrectly() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal expectedTax = new BigDecimal("8.50");
        
        BigDecimal actualTax = calculator.calculateTax(amount);
        
        assertEquals(expectedTax, actualTax);
    }

    @Test
    @DisplayName("Should return zero tax for null amount")
    void shouldReturnZeroForNullAmount() {
        BigDecimal tax = calculator.calculateTax(null);
        assertEquals(BigDecimal.ZERO, tax);
    }

    @Test
    @DisplayName("Should return zero tax for negative amounts")
    void shouldReturnZeroForNegativeAmount() {
        BigDecimal negativeAmount = new BigDecimal("-50.00");
        BigDecimal tax = calculator.calculateTax(negativeAmount);
        assertEquals(BigDecimal.ZERO, tax);
    }

    @Test
    @DisplayName("Should return zero tax for zero amount")
    void shouldReturnZeroForZeroAmount() {
        BigDecimal tax = calculator.calculateTax(BigDecimal.ZERO);
        assertEquals(new BigDecimal("0.00"), tax);
    }

    @ParameterizedTest
    @ValueSource(strings = {"10.00", "25.50", "100.99", "1000.00"})
    @DisplayName("Should calculate tax with proper rounding")
    void shouldCalculateTaxWithProperRounding(String amountStr) {
        BigDecimal amount = new BigDecimal(amountStr);
        BigDecimal expectedTax = amount.multiply(BigDecimal.valueOf(DEFAULT_TAX_RATE))
                .setScale(2, RoundingMode.HALF_UP);
        
        BigDecimal actualTax = calculator.calculateTax(amount);
        
        assertEquals(expectedTax, actualTax);
        assertEquals(2, actualTax.scale());
    }

    @Test
    @DisplayName("Should return correct tax rate")
    void shouldReturnCorrectTaxRate() {
        BigDecimal expectedRate = BigDecimal.valueOf(DEFAULT_TAX_RATE);
        BigDecimal actualRate = calculator.getTaxRate();
        
        assertEquals(expectedRate, actualRate);
    }

    @Test
    @DisplayName("Should initialize with custom tax rate")
    void shouldInitializeWithCustomTaxRate() {
        double customRate = 0.10; // 10%
        SalesTaxCalculator customCalculator = new SalesTaxCalculator(customRate);
        
        BigDecimal expectedRate = BigDecimal.valueOf(customRate);
        assertEquals(expectedRate, customCalculator.getTaxRate());
        
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal expectedTax = new BigDecimal("10.00");
        assertEquals(expectedTax, customCalculator.calculateTax(amount));
    }
}