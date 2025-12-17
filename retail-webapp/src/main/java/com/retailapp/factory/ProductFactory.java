package com.retailapp.factory;

import com.retailapp.dto.request.CreateProductRequest;
import com.retailapp.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductFactory {

    public Product createFromRequest(CreateProductRequest request) {
        return Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .category(request.getCategory())
                .imageUrl(request.getImageUrl())
                .build();
    }

    public Product updateFromRequest(Product existing, CreateProductRequest request) {
        existing.setName(request.getName());
        existing.setDescription(request.getDescription());
        existing.setPrice(request.getPrice());
        existing.setStock(request.getStock());
        existing.setCategory(request.getCategory());
        existing.setImageUrl(request.getImageUrl());
        return existing;
    }
}
