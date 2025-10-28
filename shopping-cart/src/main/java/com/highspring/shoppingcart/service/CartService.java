package com.highspring.shoppingcart.service;
import com.highspring.shoppingcart.domain.model.Cart;
import com.highspring.shoppingcart.dto.CartSummary;

/**
 * Service interface for cart operations
 * Follows Dependency Inversion Principle - high-level modules depend on abstractions
 */
public interface CartService {
    CartSummary calculateCartTotal(Cart cart);
}