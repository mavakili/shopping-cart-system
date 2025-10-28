package com.highspring.shoppingcart.controller;

import com.highspring.shoppingcart.dto.ValidationErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST) // Sets the HTTP status code to 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ValidationErrorResponse handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        // Iterate over all validation errors and map the field name to its message
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        // Return the custom formatted response
        return new ValidationErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Failed",
                errors
        );
    }


    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({HttpMessageNotReadableException.class, com.fasterxml.jackson.databind.exc.InvalidFormatException.class})
    public ValidationErrorResponse handleJsonParseAndConversionExceptions(Exception ex) {
        Map<String, String> errors = new HashMap<>();
        // unwrap InvalidFormatException when it's wrapped by HttpMessageNotReadableException
        com.fasterxml.jackson.databind.exc.InvalidFormatException ife = null;
        if (ex instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException) {
            ife = (com.fasterxml.jackson.databind.exc.InvalidFormatException) ex;
        } else if (ex instanceof HttpMessageNotReadableException) {
            Throwable cause = ex.getCause();
            if (cause instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException) {
                ife = (com.fasterxml.jackson.databind.exc.InvalidFormatException) cause;
            }
        }

        if (ife != null) {
            // build field path (e.g., "items[0].quantity")
            String fieldPath = ife.getPath().stream()
                    .map(ref -> {
                        String name = ref.getFieldName();
                        if (ref.getIndex() >= 0) return name + "[" + ref.getIndex() + "]";
                        return name == null ? "" : name;
                    })
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.joining("."));

            String targetType = ife.getTargetType() != null ? ife.getTargetType().getSimpleName() : "expected type";
            String invalidValue = ife.getValue() == null ? "null" : ife.getValue().toString();

            errors.put(fieldPath.isEmpty() ? "requestBody" : fieldPath,
                    String.format("Invalid value '%s' (expected %s)", invalidValue, targetType));

            return new ValidationErrorResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    "JSON parse / type conversion failed",
                    errors
            );
        }

        // fallback for other unreadable JSON errors
        errors.put("requestBody", "Malformed JSON or unreadable request");
        return new ValidationErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "JSON parse / type conversion failed",
                errors
        );
    }
}
