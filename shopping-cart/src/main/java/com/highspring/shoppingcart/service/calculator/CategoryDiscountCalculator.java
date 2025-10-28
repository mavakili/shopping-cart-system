package com.highspring.shoppingcart.service.calculator;

import com.highspring.shoppingcart.domain.enums.Category;
import com.highspring.shoppingcart.service.calculator.DiscountCalculator;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Implementation of discount calculator based on product category
 * Follows Open/Closed Principle - open for extension through categories, closed for modification
 */
@Component
public class CategoryDiscountCalculator implements DiscountCalculator {

    @Override
    public BigDecimal calculateDiscount(BigDecimal amount, Category category) {
        if (amount == null || category == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal discountRate = BigDecimal.valueOf(category.getDiscountPercentage() / 100);
        return amount.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getDiscountPercentage(Category category) {
        return category != null ? BigDecimal.valueOf(category.getDiscountPercentage()) : BigDecimal.ZERO;
    }
}