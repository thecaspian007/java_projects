package com.retailapp.dao;

import com.retailapp.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerDao {
    
    List<Customer> findAll();
    
    Optional<Customer> findById(Long id);
    
    Optional<Customer> findByEmail(String email);
    
    Customer save(Customer customer);
    
    Customer update(Customer customer);
    
    void deleteById(Long id);
    
    boolean existsById(Long id);
    
    boolean existsByEmail(String email);
}
