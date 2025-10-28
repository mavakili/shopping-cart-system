package com.highspring.shoppingcart.service.calculator;

import com.highspring.shoppingcart.domain.enums.Category;
import java.math.BigDecimal;

/**
 * Interface for discount calculation
 */
public interface DiscountCalculator {
    BigDecimal calculateDiscount(BigDecimal amount, Category category);
    BigDecimal getDiscountPercentage(Category category);
}