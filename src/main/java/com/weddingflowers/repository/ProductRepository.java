package com.weddingflowers.repository;

import com.weddingflowers.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByEnabledTrue();

    List<Product> findByCategory(String category);

    List<Product> findByCategoryAndEnabledTrue(String category);
}
