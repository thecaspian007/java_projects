package com.retailapp.dao;

import com.retailapp.model.Order;
import com.retailapp.model.OrderItem;
import com.retailapp.model.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderDao {
    
    List<Order> findAll();
    
    Optional<Order> findById(Long id);
    
    List<Order> findByCustomerId(Long customerId);
    
    List<Order> findByStatus(OrderStatus status);
    
    Order save(Order order);
    
    Order update(Order order);
    
    void updateStatus(Long orderId, OrderStatus status);
    
    void deleteById(Long id);
    
    // Order Items
    List<OrderItem> findItemsByOrderId(Long orderId);
    
    OrderItem saveItem(OrderItem item);
    
    void deleteItemsByOrderId(Long orderId);
}
