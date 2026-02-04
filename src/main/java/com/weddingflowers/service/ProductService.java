package com.weddingflowers.service;

import com.weddingflowers.model.Product;
import com.weddingflowers.model.ProductRequest;
import com.weddingflowers.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getEnabledProducts() {
        return productRepository.findByEnabledTrue();
    }

    @SuppressWarnings("null")
    @NonNull
    public Product getProductById(@NonNull Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    public Product createProduct(ProductRequest request) {
        Product product = new Product(
                request.getName(),
                request.getCategory(),
                request.getPrice(),
                request.getDescription(),
                request.getImage(),
                request.getEnabled() != null ? request.getEnabled() : true);
        return productRepository.save(product);
    }

    public Product updateProduct(@NonNull Long id, ProductRequest request) {
        Product product = getProductById(id);
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setDescription(request.getDescription());
        product.setImage(request.getImage());
        if (request.getEnabled() != null) {
            product.setEnabled(request.getEnabled());
        }
        return productRepository.save(product);
    }

    public void deleteProduct(@NonNull Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    public Product toggleEnabled(@NonNull Long id) {
        Product product = getProductById(id);
        product.setEnabled(!product.getEnabled());
        return productRepository.save(product);
    }
}
