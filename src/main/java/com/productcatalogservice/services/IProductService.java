package com.productcatalogservice.services;

import com.productcatalogservice.exceptions.ProductNotExistException;
import com.productcatalogservice.models.Product;

import java.util.List;

public interface IProductService {
    List<Product> getAllProducts();
    Product getProductById(Long id) throws ProductNotExistException;
    Product createProduct(Product product);

    Product replaceProduct(Product newProduct, Long id);
    Boolean deleteProductById(Long id);
}



