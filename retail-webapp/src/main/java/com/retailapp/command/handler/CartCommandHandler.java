package com.retailapp.command.handler;

import com.retailapp.command.AddToCartCommand;
import com.retailapp.dto.request.AddToCartRequest;
import com.retailapp.model.Cart;
import com.retailapp.model.CartItem;
import com.retailapp.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CartCommandHandler {

    private final CartService cartService;

    /**
     * Handle add to cart command.
     */
    public CartItem handleAddToCart(AddToCartCommand command) {
        log.info("Handling add to cart: customer={}, product={}, quantity={}",
                command.getCustomerId(), command.getProductId(), command.getQuantity());
        
        AddToCartRequest request = AddToCartRequest.builder()
                .customerId(command.getCustomerId())
                .productId(command.getProductId())
                .quantity(command.getQuantity())
                .build();
        
        return cartService.addToCart(request);
    }

    /**
     * Handle update cart item quantity.
     */
    public CartItem handleUpdateQuantity(Long customerId, Long productId, int quantity) {
        log.info("Handling update cart item: customer={}, product={}, newQuantity={}",
                customerId, productId, quantity);
        
        return cartService.updateCartItemQuantity(customerId, productId, quantity);
    }

    /**
     * Handle remove from cart.
     */
    public void handleRemoveFromCart(Long customerId, Long productId) {
        log.info("Handling remove from cart: customer={}, product={}",
                customerId, productId);
        
        cartService.removeFromCart(customerId, productId);
    }

    /**
     * Handle clear cart.
     */
    public void handleClearCart(Long customerId) {
        log.info("Handling clear cart for customer: {}", customerId);
        cartService.clearCart(customerId);
    }

    /**
     * Handle get cart.
     */
    public Cart handleGetCart(Long customerId) {
        log.info("Handling get cart for customer: {}", customerId);
        return cartService.getCartByCustomerId(customerId);
    }
}
