package com.retailapp.processor;

import com.retailapp.model.Product;
import com.retailapp.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryProcessor {

    private final ProductService productService;

    /**
     * Check if sufficient inventory is available for a product.
     */
    public boolean checkAvailability(Long productId, int requiredQuantity) {
        Product product = productService.getProductById(productId);
        boolean available = product.getStock() >= requiredQuantity;
        
        log.debug("Inventory check for product {}: required={}, available={}, sufficient={}",
                productId, requiredQuantity, product.getStock(), available);
        
        return available;
    }

    /**
     * Reserve inventory for an order (decrease stock).
     * Returns true if reservation was successful.
     */
    public boolean reserveInventory(Long productId, int quantity) {
        log.info("Reserving {} units of product {}", quantity, productId);
        return productService.updateStock(productId, -quantity);
    }

    /**
     * Release reserved inventory (increase stock).
     * Used when an order is cancelled.
     */
    public boolean releaseInventory(Long productId, int quantity) {
        log.info("Releasing {} units of product {}", quantity, productId);
        return productService.updateStock(productId, quantity);
    }

    /**
     * Replenish inventory (add new stock).
     */
    public boolean replenishInventory(Long productId, int quantity) {
        log.info("Replenishing {} units of product {}", quantity, productId);
        return productService.updateStock(productId, quantity);
    }

    /**
     * Get current stock level for a product.
     */
    public int getCurrentStock(Long productId) {
        Product product = productService.getProductById(productId);
        return product.getStock();
    }

    /**
     * Check if a product is low on stock (below threshold).
     */
    public boolean isLowStock(Long productId, int threshold) {
        int currentStock = getCurrentStock(productId);
        boolean isLow = currentStock <= threshold;
        
        if (isLow) {
            log.warn("Product {} is low on stock: {} units remaining (threshold: {})",
                    productId, currentStock, threshold);
        }
        
        return isLow;
    }
}
