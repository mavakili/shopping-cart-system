package com.highspring.shoppingcart.service.calculator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Implementation of tax calculator for sales tax
 * Follows Single Responsibility Principle - only handles tax calculation
 */
@Component
public class SalesTaxCalculator implements TaxCalculator {

    private final BigDecimal taxRate;

    public SalesTaxCalculator(@Value("${cart.sales.tax.rate:0.085}") Double taxRate) {
        this.taxRate = BigDecimal.valueOf(taxRate);
    }

    @Override
    public BigDecimal calculateTax(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getTaxRate() {
        return taxRate;
    }
}