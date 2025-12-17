package com.retailapp.service;

import com.retailapp.dao.CartDao;
import com.retailapp.dto.request.AddToCartRequest;
import com.retailapp.exception.ResourceNotFoundException;
import com.retailapp.model.Cart;
import com.retailapp.model.CartItem;
import com.retailapp.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartDao cartDao;
    private final ProductService productService;
    private final CustomerService customerService;

    public Cart getCartByCustomerId(Long customerId) {
        // Validate customer exists
        customerService.getCustomerById(customerId);
        
        Cart cart = cartDao.findByCustomerId(customerId)
                .orElseGet(() -> createCartForCustomer(customerId));
        
        // Populate product details for each item
        populateProductDetails(cart);
        
        return cart;
    }

    @Transactional
    public Cart createCartForCustomer(Long customerId) {
        customerService.getCustomerById(customerId);
        
        Cart cart = Cart.builder()
                .customerId(customerId)
                .build();
        return cartDao.save(cart);
    }

    @Transactional
    public CartItem addToCart(AddToCartRequest request) {
        // Validate customer and product exist
        customerService.getCustomerById(request.getCustomerId());
        Product product = productService.getProductById(request.getProductId());
        
        // Get or create cart
        Cart cart = cartDao.findByCustomerId(request.getCustomerId())
                .orElseGet(() -> createCartForCustomer(request.getCustomerId()));
        
        // Check stock
        if (!productService.hasEnoughStock(request.getProductId(), request.getQuantity())) {
            throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
        }
        
        CartItem item = CartItem.builder()
                .cartId(cart.getId())
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .build();
        
        CartItem savedItem = cartDao.saveItem(item);
        savedItem.setProduct(product);
        return savedItem;
    }

    @Transactional
    public CartItem updateCartItemQuantity(Long customerId, Long productId, int quantity) {
        Cart cart = cartDao.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "customerId", customerId));
        
        if (quantity <= 0) {
            cartDao.deleteItem(cart.getId(), productId);
            return null;
        }
        
        // Check stock
        if (!productService.hasEnoughStock(productId, quantity)) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        
        CartItem updatedItem = cartDao.updateItemQuantity(cart.getId(), productId, quantity);
        if (updatedItem != null) {
            updatedItem.setProduct(productService.getProductById(productId));
        }
        return updatedItem;
    }

    @Transactional
    public void removeFromCart(Long customerId, Long productId) {
        Cart cart = cartDao.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "customerId", customerId));
        
        cartDao.deleteItem(cart.getId(), productId);
    }

    @Transactional
    public void clearCart(Long customerId) {
        Cart cart = cartDao.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "customerId", customerId));
        
        cartDao.clearCart(cart.getId());
    }

    public BigDecimal calculateCartTotal(Long customerId) {
        Cart cart = getCartByCustomerId(customerId);
        
        return cart.getItems().stream()
                .map(item -> {
                    Product product = item.getProduct();
                    return product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void populateProductDetails(Cart cart) {
        if (cart.getItems() == null) return;
        
        for (CartItem item : cart.getItems()) {
            try {
                Product product = productService.getProductById(item.getProductId());
                item.setProduct(product);
            } catch (ResourceNotFoundException e) {
                log.warn("Product {} not found for cart item", item.getProductId());
            }
        }
    }
}
