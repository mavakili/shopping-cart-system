package com.highspring.shoppingcart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryInfo {
    private String code;
    private String displayName;
    private Double discountPercentage;
}