package com.retailapp.command.handler;

import com.retailapp.command.CreateOrderCommand;
import com.retailapp.dto.request.CreateOrderRequest;
import com.retailapp.model.Order;
import com.retailapp.service.CartService;
import com.retailapp.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCommandHandler {

    private final OrderService orderService;
    private final CartService cartService;

    /**
     * Handle create order command.
     * Converts command to request and delegates to service.
     */
    public Order handleCreateOrder(CreateOrderCommand command) {
        log.info("Handling create order command for customer: {}", command.getCustomerId());
        
        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(command.getCustomerId())
                .items(command.getItems().stream()
                        .map(item -> CreateOrderRequest.OrderItemRequest.builder()
                                .productId(item.getProductId())
                                .quantity(item.getQuantity())
                                .build())
                        .collect(Collectors.toList()))
                .shippingAddress(command.getShippingAddress())
                .paymentMethod(command.getPaymentMethod())
                .build();
        
        return orderService.createOrder(request);
    }

    /**
     * Handle create order from cart command.
     * Creates an order from all items in the customer's cart.
     */
    public Order handleCreateOrderFromCart(Long customerId, String shippingAddress, String paymentMethod) {
        log.info("Handling create order from cart for customer: {}", customerId);
        
        var cart = cartService.getCartByCustomerId(customerId);
        
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
        
        CreateOrderCommand command = CreateOrderCommand.builder()
                .customerId(customerId)
                .items(cart.getItems().stream()
                        .map(item -> CreateOrderCommand.OrderItemCommand.builder()
                                .productId(item.getProductId())
                                .quantity(item.getQuantity())
                                .build())
                        .collect(Collectors.toList()))
                .shippingAddress(shippingAddress)
                .paymentMethod(paymentMethod)
                .build();
        
        Order order = handleCreateOrder(command);
        
        // Clear the cart after successful order
        cartService.clearCart(customerId);
        
        return order;
    }
}
