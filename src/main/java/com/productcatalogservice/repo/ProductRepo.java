package com.productcatalogservice.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.productcatalogservice.models.Product;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepo extends JpaRepository<Product, Long>{
	@Override
	public List<Product> findAll();
	
	@Override
	public Optional<Product> findById(Long id);
	
	
	public List<Product> findByPriceBetween(double minAmount, double maxAmount);
	
	public List<Product> findAllByOrderByPrice();
	
	@Query(value = "select p.description from Product p where p.id = :id")
	public String getProductDescription(Product p);
	
	@Override
	public Product save(Product product);
}
