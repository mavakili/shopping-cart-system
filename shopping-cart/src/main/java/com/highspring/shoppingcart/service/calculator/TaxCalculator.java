package com.highspring.shoppingcart.service.calculator;

import java.math.BigDecimal;

/**
 * Interface for tax calculation - follows Interface Segregation Principle
 */
public interface TaxCalculator {
    BigDecimal calculateTax(BigDecimal amount);
    BigDecimal getTaxRate();
}