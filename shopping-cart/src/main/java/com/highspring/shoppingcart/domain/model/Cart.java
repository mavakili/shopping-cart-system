package com.highspring.shoppingcart.domain.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Domain model representing a shopping cart
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cart {

    @NotEmpty(message = "Cart must contain at least one item")
    @Valid
    private List<CartItem> items;

    private static final BigDecimal SALES_TAX_RATE = BigDecimal.valueOf(0.085); // 8.5%

    /**
     * Calculate the subtotal before discounts
     */
    public BigDecimal getOriginalSubtotal() {
        return items.stream()
                .map(CartItem::getItemTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate the total discount amount
     */
    public BigDecimal getTotalDiscount() {
        return items.stream()
                .map(CartItem::getDiscountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate the subtotal after applying discounts
     */
    public BigDecimal getDiscountedSubtotal() {
        return items.stream()
                .map(CartItem::getDiscountedTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate the sales tax amount on the discounted subtotal
     */
    public BigDecimal getSalesTaxAmount() {
        return getDiscountedSubtotal()
                .multiply(SALES_TAX_RATE)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate the total cost including tax
     */
    public BigDecimal getTotalCost() {
        return getDiscountedSubtotal()
                .add(getSalesTaxAmount())
                .setScale(2, RoundingMode.HALF_UP);
    }
}