package com.highspring.shoppingcart.controller;

import com.highspring.shoppingcart.domain.model.Cart;
import com.highspring.shoppingcart.dto.CartSummary;
import com.highspring.shoppingcart.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for shopping cart operations
 */
@Slf4j
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    /**
     * Calculate the total cost of a shopping cart including tax
     */
    @PostMapping("/calculate")
    public ResponseEntity<CartSummary> calculateCartTotal(@Valid @RequestBody Cart cart) {
        log.info("Received cart calculation request with {} items", cart.getItems().size());
        CartSummary summary = cartService.calculateCartTotal(cart);
        return ResponseEntity.ok(summary);
    }
}