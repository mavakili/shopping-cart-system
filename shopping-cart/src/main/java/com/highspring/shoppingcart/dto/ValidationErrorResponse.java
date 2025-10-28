package com.highspring.shoppingcart.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.Map;

@Data
@AllArgsConstructor
public class ValidationErrorResponse {
    private final int status;
    private final String error;
    private final Map<String, String> fieldErrors; // Key: fieldName, Value: errorMessage
}
