package com.highspring.shoppingcart.service;

import com.highspring.shoppingcart.domain.model.Cart;
import com.highspring.shoppingcart.domain.model.CartItem;
import com.highspring.shoppingcart.dto.CartSummary;
import com.highspring.shoppingcart.service.calculator.DiscountCalculator;
import com.highspring.shoppingcart.service.calculator.TaxCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for cart operations
 * Follows Dependency Inversion Principle - depends on abstractions (interfaces)
 * Follows Single Responsibility Principle - coordinates cart calculations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final TaxCalculator taxCalculator;
    private final DiscountCalculator discountCalculator;

    @Override
    public CartSummary calculateCartTotal(Cart cart) {
        log.debug("Calculating cart total for {} items", cart.getItems().size());

        List<CartSummary.ItemSummary> itemSummaries = cart.getItems().stream()
                .map(this::createItemSummary)
                .collect(Collectors.toList());

        BigDecimal originalSubtotal = cart.getOriginalSubtotal();
        BigDecimal totalDiscount = cart.getTotalDiscount();
        BigDecimal discountedSubtotal = cart.getDiscountedSubtotal();
        BigDecimal salesTaxAmount = taxCalculator.calculateTax(discountedSubtotal);
        BigDecimal totalCost = discountedSubtotal.add(salesTaxAmount);

        CartSummary summary = CartSummary.builder()
                .items(itemSummaries)
                .originalSubtotal(originalSubtotal)
                .totalDiscount(totalDiscount)
                .discountedSubtotal(discountedSubtotal)
                .salesTaxAmount(salesTaxAmount)
                .totalCost(totalCost)
                .salesTaxRate(taxCalculator.getTaxRate().multiply(BigDecimal.valueOf(100)))
                .build();

        log.info("Cart calculation completed. Total: ${}", totalCost);
        return summary;
    }

    private CartSummary.ItemSummary createItemSummary(CartItem item) {
        return CartSummary.ItemSummary.builder()
                .name(item.getName())
                .category(item.getCategory().getDisplayName())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .itemTotal(item.getItemTotal())
                .discountPercentage(discountCalculator.getDiscountPercentage(item.getCategory()))
                .discountAmount(item.getDiscountAmount())
                .discountedTotal(item.getDiscountedTotal())
                .build();
    }
}
