package com.productcatalogservice.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.productcatalogservice.exceptions.ProductNotExistException;
import com.productcatalogservice.models.Product;
import com.productcatalogservice.repo.ProductRepo;

@Service
public class StorageProductService implements IProductService{
	@Autowired 
	public ProductRepo repo;
	@Override
	public List<Product> getAllProducts() {
		// TODO Auto-generated method stub
		List<Product> products = repo.findAll();
		return products;
	}

	@Override
	public Product getProductById(Long id) throws ProductNotExistException {
		// TODO Auto-generated method stub
		Optional<Product> product = repo.findById(id);
		//Product prod=new Product();
		if(product.isEmpty()) {
			throw new ProductNotExistException("Product with "+id+" not found");
		}else {
			return product.get();
		}
	}

	@Override
	public Product createProduct(Product product) {
		// TODO Auto-generated method stub
		Product p = repo.save(product);
		return p;
	}

	@Override
	public Product replaceProduct(Product newProduct, Long id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean deleteProductById(Long id) {
		// TODO Auto-generated method stub
		if(repo.existsById(id)) {
			repo.deleteById(id);
			return true;
		}
		return false;
	}

}
