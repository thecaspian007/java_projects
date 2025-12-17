package com.retailapp.controller;

import com.retailapp.command.handler.CartCommandHandler;
import com.retailapp.dto.request.AddToCartRequest;
import com.retailapp.dto.response.ApiResponse;
import com.retailapp.model.Cart;
import com.retailapp.model.CartItem;
import com.retailapp.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;
    private final CartCommandHandler cartCommandHandler;

    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse<Cart>> getCart(@PathVariable Long customerId) {
        Cart cart = cartCommandHandler.handleGetCart(customerId);
        return ResponseEntity.ok(ApiResponse.success(cart, "Cart retrieved successfully"));
    }

    @GetMapping("/{customerId}/total")
    public ResponseEntity<ApiResponse<Map<String, BigDecimal>>> getCartTotal(@PathVariable Long customerId) {
        BigDecimal total = cartService.calculateCartTotal(customerId);
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("total", total), 
                "Cart total calculated successfully"
        ));
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<CartItem>> addToCart(@Valid @RequestBody AddToCartRequest request) {
        CartItem item = cartService.addToCart(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(item, "Item added to cart successfully"));
    }

    @PutMapping("/{customerId}/item/{productId}")
    public ResponseEntity<ApiResponse<CartItem>> updateCartItemQuantity(
            @PathVariable Long customerId,
            @PathVariable Long productId,
            @RequestParam int quantity) {
        CartItem item = cartCommandHandler.handleUpdateQuantity(customerId, productId, quantity);
        if (item == null) {
            return ResponseEntity.ok(ApiResponse.success(null, "Item removed from cart"));
        }
        return ResponseEntity.ok(ApiResponse.success(item, "Cart item updated successfully"));
    }

    @DeleteMapping("/{customerId}/item/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(
            @PathVariable Long customerId,
            @PathVariable Long productId) {
        cartCommandHandler.handleRemoveFromCart(customerId, productId);
        return ResponseEntity.ok(ApiResponse.success(null, "Item removed from cart successfully"));
    }

    @DeleteMapping("/{customerId}/clear")
    public ResponseEntity<ApiResponse<Void>> clearCart(@PathVariable Long customerId) {
        cartCommandHandler.handleClearCart(customerId);
        return ResponseEntity.ok(ApiResponse.success(null, "Cart cleared successfully"));
    }
}
