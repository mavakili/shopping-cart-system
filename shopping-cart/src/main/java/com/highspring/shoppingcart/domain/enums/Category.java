package com.highspring.shoppingcart.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Product categories with associated discount percentages
 */
@Getter
@RequiredArgsConstructor
public enum Category {
    ELECTRONICS("Electronics", 10.0),
    CLOTHING("Clothing", 15.0),
    GROCERIES("Groceries", 5.0),
    BOOKS("Books", 12.0),
    TOYS("Toys", 8.0);

    private final String displayName;
    private final Double discountPercentage;
}