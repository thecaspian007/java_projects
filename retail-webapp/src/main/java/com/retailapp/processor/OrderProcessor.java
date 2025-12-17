package com.retailapp.processor;

import com.retailapp.dto.request.CreateOrderRequest;
import com.retailapp.exception.InsufficientStockException;
import com.retailapp.model.Product;
import com.retailapp.service.CustomerService;
import com.retailapp.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderProcessor {

    private final CustomerService customerService;
    private final ProductService productService;
    private final InventoryProcessor inventoryProcessor;
    private final PaymentProcessor paymentProcessor;

    /**
     * Process a new order through the order pipeline:
     * 1. Validate customer exists
     * 2. Validate all products exist
     * 3. Check inventory availability
     * 4. Process payment (simulated)
     */
    public void processNewOrder(CreateOrderRequest request) {
        log.info("Processing new order for customer: {}", request.getCustomerId());
        
        // Step 1: Validate customer
        validateCustomer(request.getCustomerId());
        
        // Step 2: Validate products and check inventory
        for (CreateOrderRequest.OrderItemRequest item : request.getItems()) {
            validateProduct(item.getProductId());
            validateInventory(item.getProductId(), item.getQuantity());
        }
        
        // Step 3: Simulate payment processing
        paymentProcessor.processPayment(request.getPaymentMethod(), calculateTotal(request));
        
        log.info("Order validation completed for customer: {}", request.getCustomerId());
    }

    private void validateCustomer(Long customerId) {
        customerService.getCustomerById(customerId); // Throws if not found
        log.debug("Customer {} validated", customerId);
    }

    private void validateProduct(Long productId) {
        productService.getProductById(productId); // Throws if not found
        log.debug("Product {} validated", productId);
    }

    private void validateInventory(Long productId, int quantity) {
        Product product = productService.getProductById(productId);
        if (!inventoryProcessor.checkAvailability(productId, quantity)) {
            throw new InsufficientStockException(product.getName(), product.getStock(), quantity);
        }
        log.debug("Inventory validated for product {}: {} units available", productId, product.getStock());
    }

    private java.math.BigDecimal calculateTotal(CreateOrderRequest request) {
        return request.getItems().stream()
                .map(item -> {
                    Product product = productService.getProductById(item.getProductId());
                    return product.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity()));
                })
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }
}
