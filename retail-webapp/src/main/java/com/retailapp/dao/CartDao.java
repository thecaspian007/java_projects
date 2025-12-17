package com.retailapp.dao;

import com.retailapp.model.Cart;
import com.retailapp.model.CartItem;

import java.util.List;
import java.util.Optional;

public interface CartDao {
    
    Optional<Cart> findById(Long id);
    
    Optional<Cart> findByCustomerId(Long customerId);
    
    Cart save(Cart cart);
    
    void deleteById(Long id);
    
    void deleteByCustomerId(Long customerId);
    
    // Cart Items
    List<CartItem> findItemsByCartId(Long cartId);
    
    Optional<CartItem> findCartItem(Long cartId, Long productId);
    
    CartItem saveItem(CartItem item);
    
    CartItem updateItemQuantity(Long cartId, Long productId, int quantity);
    
    void deleteItem(Long cartId, Long productId);
    
    void clearCart(Long cartId);
}
