package com.retailapp.service;

import com.retailapp.dao.OrderDao;
import com.retailapp.dto.request.CreateOrderRequest;
import com.retailapp.exception.ResourceNotFoundException;
import com.retailapp.factory.OrderFactory;
import com.retailapp.model.*;
import com.retailapp.processor.OrderProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderDao orderDao;
    private final OrderFactory orderFactory;
    private final OrderProcessor orderProcessor;
    private final CustomerService customerService;
    private final ProductService productService;

    public List<Order> getAllOrders() {
        List<Order> orders = orderDao.findAll();
        orders.forEach(this::populateOrderDetails);
        return orders;
    }

    public Order getOrderById(Long id) {
        Order order = orderDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
        populateOrderDetails(order);
        return order;
    }

    public List<Order> getOrdersByCustomerId(Long customerId) {
        customerService.getCustomerById(customerId); // Validate customer exists
        List<Order> orders = orderDao.findByCustomerId(customerId);
        orders.forEach(this::populateOrderDetails);
        return orders;
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderDao.findByStatus(status);
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        // Process the order (validation, inventory check, etc.)
        orderProcessor.processNewOrder(request);
        
        // Create order using factory
        Order order = orderFactory.createFromRequest(request, productService);
        Order savedOrder = orderDao.save(order);
        
        // Save order items
        for (OrderItem item : order.getItems()) {
            item.setOrderId(savedOrder.getId());
            orderDao.saveItem(item);
        }
        
        // Update inventory
        for (OrderItem item : order.getItems()) {
            productService.updateStock(item.getProductId(), -item.getQuantity());
        }
        
        log.info("Created order {} for customer {}", savedOrder.getId(), request.getCustomerId());
        return getOrderById(savedOrder.getId());
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = getOrderById(orderId);
        OrderStatus currentStatus = order.getStatus();
        
        // Validate status transition
        validateStatusTransition(currentStatus, newStatus);
        
        orderDao.updateStatus(orderId, newStatus);
        
        // If cancelled, restore inventory
        if (newStatus == OrderStatus.CANCELLED && currentStatus != OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                productService.updateStock(item.getProductId(), item.getQuantity());
            }
        }
        
        log.info("Updated order {} status from {} to {}", orderId, currentStatus, newStatus);
        return getOrderById(orderId);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        
        // Only allow deletion of pending/cancelled orders
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot delete order in " + order.getStatus() + " status");
        }
        
        orderDao.deleteById(id);
        log.info("Deleted order {}", id);
    }

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Define valid transitions
        boolean validTransition = switch (currentStatus) {
            case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.PROCESSING || newStatus == OrderStatus.CANCELLED;
            case PROCESSING -> newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CANCELLED;
            case SHIPPED -> newStatus == OrderStatus.DELIVERED;
            case DELIVERED -> newStatus == OrderStatus.REFUNDED;
            case CANCELLED, REFUNDED -> false;
        };
        
        if (!validTransition) {
            throw new IllegalStateException(
                "Invalid status transition from " + currentStatus + " to " + newStatus);
        }
    }

    private void populateOrderDetails(Order order) {
        // Populate customer details
        try {
            Customer customer = customerService.getCustomerById(order.getCustomerId());
            order.setCustomer(customer);
        } catch (ResourceNotFoundException e) {
            log.warn("Customer {} not found for order {}", order.getCustomerId(), order.getId());
        }
        
        // Populate product details for order items
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                try {
                    Product product = productService.getProductById(item.getProductId());
                    item.setProduct(product);
                } catch (ResourceNotFoundException e) {
                    log.warn("Product {} not found for order item", item.getProductId());
                }
            }
        }
    }
}
