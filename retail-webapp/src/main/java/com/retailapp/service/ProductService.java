package com.retailapp.service;

import com.retailapp.dao.ProductDao;
import com.retailapp.dto.request.CreateProductRequest;
import com.retailapp.exception.ResourceNotFoundException;
import com.retailapp.factory.ProductFactory;
import com.retailapp.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductDao productDao;
    private final ProductFactory productFactory;

    public List<Product> getAllProducts() {
        return productDao.findAll();
    }

    public Product getProductById(Long id) {
        return productDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }

    public List<Product> getProductsByCategory(String category) {
        return productDao.findByCategory(category);
    }

    public List<Product> searchProducts(String keyword) {
        return productDao.searchByName(keyword);
    }

    @Transactional
    public Product createProduct(CreateProductRequest request) {
        Product product = productFactory.createFromRequest(request);
        return productDao.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, CreateProductRequest request) {
        Product existingProduct = getProductById(id);
        Product updatedProduct = productFactory.updateFromRequest(existingProduct, request);
        return productDao.update(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productDao.existsById(id)) {
            throw new ResourceNotFoundException("Product", "id", id);
        }
        productDao.deleteById(id);
    }

    @Transactional
    public boolean updateStock(Long productId, int quantityChange) {
        if (!productDao.existsById(productId)) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }
        return productDao.updateStock(productId, quantityChange);
    }

    public boolean hasEnoughStock(Long productId, int requiredQuantity) {
        Product product = getProductById(productId);
        return product.getStock() >= requiredQuantity;
    }
}
