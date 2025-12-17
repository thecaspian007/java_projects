package com.retailapp.service;

import com.retailapp.dao.CustomerDao;
import com.retailapp.dto.request.CreateCustomerRequest;
import com.retailapp.exception.ResourceNotFoundException;
import com.retailapp.model.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerDao customerDao;

    public List<Customer> getAllCustomers() {
        return customerDao.findAll();
    }

    public Customer getCustomerById(Long id) {
        return customerDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }

    public Customer getCustomerByEmail(String email) {
        return customerDao.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "email", email));
    }

    @Transactional
    public Customer createCustomer(CreateCustomerRequest request) {
        // Check if email already exists
        if (customerDao.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Customer with email " + request.getEmail() + " already exists");
        }
        
        Customer customer = Customer.builder()
                .email(request.getEmail())
                .name(request.getName())
                .phone(request.getPhone())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .zipCode(request.getZipCode())
                .build();
        
        return customerDao.save(customer);
    }

    @Transactional
    public Customer updateCustomer(Long id, CreateCustomerRequest request) {
        Customer existingCustomer = getCustomerById(id);
        
        // Check if email is being changed and new email already exists
        if (!existingCustomer.getEmail().equals(request.getEmail()) 
            && customerDao.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Customer with email " + request.getEmail() + " already exists");
        }
        
        existingCustomer.setEmail(request.getEmail());
        existingCustomer.setName(request.getName());
        existingCustomer.setPhone(request.getPhone());
        existingCustomer.setAddress(request.getAddress());
        existingCustomer.setCity(request.getCity());
        existingCustomer.setState(request.getState());
        existingCustomer.setZipCode(request.getZipCode());
        
        return customerDao.update(existingCustomer);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        if (!customerDao.existsById(id)) {
            throw new ResourceNotFoundException("Customer", "id", id);
        }
        customerDao.deleteById(id);
    }

    public boolean existsById(Long id) {
        return customerDao.existsById(id);
    }
}
