package com.retailapp.dao.impl;

import com.retailapp.dao.OrderDao;
import com.retailapp.model.Order;
import com.retailapp.model.OrderItem;
import com.retailapp.model.OrderStatus;
import com.retailapp.model.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class OrderDaoImpl implements OrderDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Order> orderRowMapper = (rs, rowNum) -> Order.builder()
            .id(rs.getLong("id"))
            .customerId(rs.getLong("customer_id"))
            .status(OrderStatus.valueOf(rs.getString("status")))
            .totalAmount(rs.getBigDecimal("total_amount"))
            .shippingAddress(rs.getString("shipping_address"))
            .paymentMethod(rs.getString("payment_method"))
            .paymentStatus(PaymentStatus.valueOf(rs.getString("payment_status")))
            .createdAt(rs.getTimestamp("created_at") != null ? 
                    rs.getTimestamp("created_at").toLocalDateTime() : null)
            .updatedAt(rs.getTimestamp("updated_at") != null ? 
                    rs.getTimestamp("updated_at").toLocalDateTime() : null)
            .build();

    private final RowMapper<OrderItem> orderItemRowMapper = (rs, rowNum) -> OrderItem.builder()
            .id(rs.getLong("id"))
            .orderId(rs.getLong("order_id"))
            .productId(rs.getLong("product_id"))
            .quantity(rs.getInt("quantity"))
            .unitPrice(rs.getBigDecimal("unit_price"))
            .totalPrice(rs.getBigDecimal("total_price"))
            .createdAt(rs.getTimestamp("created_at") != null ? 
                    rs.getTimestamp("created_at").toLocalDateTime() : null)
            .build();

    @Override
    public List<Order> findAll() {
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper);
    }

    @Override
    public Optional<Order> findById(Long id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        List<Order> results = jdbcTemplate.query(sql, orderRowMapper, id);
        if (results.isEmpty()) {
            return Optional.empty();
        }
        Order order = results.get(0);
        order.setItems(findItemsByOrderId(id));
        return Optional.of(order);
    }

    @Override
    public List<Order> findByCustomerId(Long customerId) {
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY created_at DESC";
        List<Order> orders = jdbcTemplate.query(sql, orderRowMapper, customerId);
        orders.forEach(order -> order.setItems(findItemsByOrderId(order.getId())));
        return orders;
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        String sql = "SELECT * FROM orders WHERE status = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper, status.name());
    }

    @Override
    public Order save(Order order) {
        String sql = "INSERT INTO orders (customer_id, status, total_amount, shipping_address, " +
                     "payment_method, payment_status) VALUES (?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, order.getCustomerId());
            ps.setString(2, order.getStatus().name());
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.setString(4, order.getShippingAddress());
            ps.setString(5, order.getPaymentMethod());
            ps.setString(6, order.getPaymentStatus().name());
            return ps;
        }, keyHolder);
        
        order.setId(keyHolder.getKey().longValue());
        log.info("Created order with ID: {}", order.getId());
        return order;
    }

    @Override
    public Order update(Order order) {
        String sql = "UPDATE orders SET status = ?, total_amount = ?, shipping_address = ?, " +
                     "payment_method = ?, payment_status = ?, updated_at = ? WHERE id = ?";
        
        jdbcTemplate.update(sql,
                order.getStatus().name(),
                order.getTotalAmount(),
                order.getShippingAddress(),
                order.getPaymentMethod(),
                order.getPaymentStatus().name(),
                Timestamp.valueOf(java.time.LocalDateTime.now()),
                order.getId());
        
        log.info("Updated order with ID: {}", order.getId());
        return findById(order.getId()).orElse(order);
    }

    @Override
    public void updateStatus(Long orderId, OrderStatus status) {
        String sql = "UPDATE orders SET status = ?, updated_at = ? WHERE id = ?";
        jdbcTemplate.update(sql, status.name(), Timestamp.valueOf(java.time.LocalDateTime.now()), orderId);
        log.info("Updated order {} status to {}", orderId, status);
    }

    @Override
    public void deleteById(Long id) {
        deleteItemsByOrderId(id);
        String sql = "DELETE FROM orders WHERE id = ?";
        jdbcTemplate.update(sql, id);
        log.info("Deleted order with ID: {}", id);
    }

    @Override
    public List<OrderItem> findItemsByOrderId(Long orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        return jdbcTemplate.query(sql, orderItemRowMapper, orderId);
    }

    @Override
    public OrderItem saveItem(OrderItem item) {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price, total_price) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, item.getOrderId());
            ps.setLong(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getUnitPrice());
            ps.setBigDecimal(5, item.getTotalPrice());
            return ps;
        }, keyHolder);
        
        item.setId(keyHolder.getKey().longValue());
        return item;
    }

    @Override
    public void deleteItemsByOrderId(Long orderId) {
        String sql = "DELETE FROM order_items WHERE order_id = ?";
        jdbcTemplate.update(sql, orderId);
    }
}
