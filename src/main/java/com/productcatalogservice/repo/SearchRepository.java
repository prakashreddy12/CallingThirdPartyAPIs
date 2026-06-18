package com.productcatalogservice.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.productcatalogservice.models.Product;
@Repository
public interface SearchRepository extends JpaRepository<Product, Long> {
	Page<Product> findByName(String name, Pageable pageable);
}
