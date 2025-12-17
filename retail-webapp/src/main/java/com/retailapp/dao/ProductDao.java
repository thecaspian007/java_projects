package com.retailapp.dao;

import com.retailapp.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductDao {
    
    List<Product> findAll();
    
    Optional<Product> findById(Long id);
    
    List<Product> findByCategory(String category);
    
    List<Product> searchByName(String keyword);
    
    Product save(Product product);
    
    Product update(Product product);
    
    void deleteById(Long id);
    
    boolean updateStock(Long productId, int quantity);
    
    boolean existsById(Long id);
}
