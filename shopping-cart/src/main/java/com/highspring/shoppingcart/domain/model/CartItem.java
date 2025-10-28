package com.highspring.shoppingcart.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.highspring.shoppingcart.domain.enums.Category;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Domain model representing an item in the shopping cart
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    @NotBlank(message = "Item name cannot be blank")
    private String name;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", inclusive = true, message = "Price must be at least 0.01")
    @Digits(integer = 10, fraction = 2, message = "Price must have at most 2 decimal places.")
    private BigDecimal price;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @NotNull(message = "Category is required")
    private Category category;

    /**
     * Calculate the total price for this item (price * quantity)
     */
    @JsonIgnore
    public BigDecimal getItemTotal() {
        if (price == null || quantity == null) {
            return BigDecimal.ZERO;
        } else {
            return price.multiply(BigDecimal.valueOf(quantity.longValue()))
                    .setScale(2, RoundingMode.HALF_UP);
        }
    }

    /**
     * Calculate the discount amount for this item based on category
     */
    @JsonIgnore
    public BigDecimal getDiscountAmount() {
        if (category == null || price == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal discountRate = BigDecimal.valueOf(category.getDiscountPercentage()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return getItemTotal().multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate the total price after applying the discount
     */
    @JsonIgnore
    public BigDecimal getDiscountedTotal() {
        return getItemTotal().subtract(getDiscountAmount()).setScale(2, RoundingMode.HALF_UP);
    }
}