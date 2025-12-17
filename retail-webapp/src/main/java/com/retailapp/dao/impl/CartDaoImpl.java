package com.retailapp.dao.impl;

import com.retailapp.dao.CartDao;
import com.retailapp.model.Cart;
import com.retailapp.model.CartItem;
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
public class CartDaoImpl implements CartDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Cart> cartRowMapper = (rs, rowNum) -> Cart.builder()
            .id(rs.getLong("id"))
            .customerId(rs.getLong("customer_id"))
            .createdAt(rs.getTimestamp("created_at") != null ? 
                    rs.getTimestamp("created_at").toLocalDateTime() : null)
            .updatedAt(rs.getTimestamp("updated_at") != null ? 
                    rs.getTimestamp("updated_at").toLocalDateTime() : null)
            .build();

    private final RowMapper<CartItem> cartItemRowMapper = (rs, rowNum) -> CartItem.builder()
            .id(rs.getLong("id"))
            .cartId(rs.getLong("cart_id"))
            .productId(rs.getLong("product_id"))
            .quantity(rs.getInt("quantity"))
            .createdAt(rs.getTimestamp("created_at") != null ? 
                    rs.getTimestamp("created_at").toLocalDateTime() : null)
            .build();

    @Override
    public Optional<Cart> findById(Long id) {
        String sql = "SELECT * FROM carts WHERE id = ?";
        List<Cart> results = jdbcTemplate.query(sql, cartRowMapper, id);
        if (results.isEmpty()) {
            return Optional.empty();
        }
        Cart cart = results.get(0);
        cart.setItems(findItemsByCartId(id));
        return Optional.of(cart);
    }

    @Override
    public Optional<Cart> findByCustomerId(Long customerId) {
        String sql = "SELECT * FROM carts WHERE customer_id = ?";
        List<Cart> results = jdbcTemplate.query(sql, cartRowMapper, customerId);
        if (results.isEmpty()) {
            return Optional.empty();
        }
        Cart cart = results.get(0);
        cart.setItems(findItemsByCartId(cart.getId()));
        return Optional.of(cart);
    }

    @Override
    public Cart save(Cart cart) {
        String sql = "INSERT INTO carts (customer_id) VALUES (?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, cart.getCustomerId());
            return ps;
        }, keyHolder);
        
        cart.setId(keyHolder.getKey().longValue());
        log.info("Created cart with ID: {} for customer: {}", cart.getId(), cart.getCustomerId());
        return cart;
    }

    @Override
    public void deleteById(Long id) {
        clearCart(id);
        String sql = "DELETE FROM carts WHERE id = ?";
        jdbcTemplate.update(sql, id);
        log.info("Deleted cart with ID: {}", id);
    }

    @Override
    public void deleteByCustomerId(Long customerId) {
        findByCustomerId(customerId).ifPresent(cart -> deleteById(cart.getId()));
    }

    @Override
    public List<CartItem> findItemsByCartId(Long cartId) {
        String sql = "SELECT * FROM cart_items WHERE cart_id = ?";
        return jdbcTemplate.query(sql, cartItemRowMapper, cartId);
    }

    @Override
    public Optional<CartItem> findCartItem(Long cartId, Long productId) {
        String sql = "SELECT * FROM cart_items WHERE cart_id = ? AND product_id = ?";
        List<CartItem> results = jdbcTemplate.query(sql, cartItemRowMapper, cartId, productId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public CartItem saveItem(CartItem item) {
        // Check if item already exists
        Optional<CartItem> existingItem = findCartItem(item.getCartId(), item.getProductId());
        
        if (existingItem.isPresent()) {
            // Update quantity
            int newQuantity = existingItem.get().getQuantity() + item.getQuantity();
            return updateItemQuantity(item.getCartId(), item.getProductId(), newQuantity);
        }
        
        String sql = "INSERT INTO cart_items (cart_id, product_id, quantity) VALUES (?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, item.getCartId());
            ps.setLong(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            return ps;
        }, keyHolder);
        
        item.setId(keyHolder.getKey().longValue());
        log.info("Added item to cart: cartId={}, productId={}, quantity={}", 
                 item.getCartId(), item.getProductId(), item.getQuantity());
        return item;
    }

    @Override
    public CartItem updateItemQuantity(Long cartId, Long productId, int quantity) {
        String sql = "UPDATE cart_items SET quantity = ? WHERE cart_id = ? AND product_id = ?";
        jdbcTemplate.update(sql, quantity, cartId, productId);
        log.info("Updated cart item quantity: cartId={}, productId={}, quantity={}", 
                 cartId, productId, quantity);
        return findCartItem(cartId, productId).orElse(null);
    }

    @Override
    public void deleteItem(Long cartId, Long productId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ? AND product_id = ?";
        jdbcTemplate.update(sql, cartId, productId);
        log.info("Removed item from cart: cartId={}, productId={}", cartId, productId);
        
        // Update cart timestamp
        String updateSql = "UPDATE carts SET updated_at = ? WHERE id = ?";
        jdbcTemplate.update(updateSql, Timestamp.valueOf(java.time.LocalDateTime.now()), cartId);
    }

    @Override
    public void clearCart(Long cartId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ?";
        jdbcTemplate.update(sql, cartId);
        log.info("Cleared all items from cart: {}", cartId);
    }
}
