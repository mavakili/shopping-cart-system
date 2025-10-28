package com.highspring.shoppingcart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Data Transfer Object for cart calculation results
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartSummary {
    private List<ItemSummary> items;
    private BigDecimal originalSubtotal;
    private BigDecimal totalDiscount;
    private BigDecimal discountedSubtotal;
    private BigDecimal salesTaxAmount;
    private BigDecimal totalCost;
    private BigDecimal salesTaxRate;

    /**
     * Item summary within the cart
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemSummary {
        private String name;
        private String category;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal itemTotal;
        private BigDecimal discountPercentage;
        private BigDecimal discountAmount;
        private BigDecimal discountedTotal;
    }
}