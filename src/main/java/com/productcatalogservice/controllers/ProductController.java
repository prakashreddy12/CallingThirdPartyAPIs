package com.productcatalogservice.controllers;


import com.productcatalogservice.dtos.ProductDTO;
import com.productcatalogservice.exceptions.ProductNotExistException;
import com.productcatalogservice.models.Product;
import com.productcatalogservice.services.IProductService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/oders")
public class ProductController {

    /*
    1. Get details of all products
    Type: GET
     */

    @Autowired
    @Qualifier("storageProductService")
    private IProductService productService;


    @GetMapping("/products")
    @CircuitBreaker(name = "productService", fallbackMethod  = "getAllAvailableProducts")
    public List<ProductDTO> getAllProducts() throws SQLException, ClassNotFoundException {
        List<Product> products = productService.getAllProducts();
        List<ProductDTO> productDTOS = new ArrayList<>();

        for(Product product: products){
            productDTOS.add(product.toProductDto());
        }
        return productDTOS;
    }

    public List<ProductDTO> getAllAvailableProducts(Exception e){
    	return Stream.of(
    			new ProductDTO(),
    			new ProductDTO()
    			).collect(Collectors.toList());
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable("id") Long id) throws ProductNotExistException {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(product.toProductDto());
    }

    @PostMapping("/products")
    public ProductDTO createProduct(@RequestBody ProductDTO product){
        return null;
    }
    @PutMapping("/products/{id}")
    public ProductDTO replaceProduct(@PathVariable("id") Long productId,
                                     @RequestBody ProductDTO productDTO) {
        //Convert ProductDTO to a product

        Product product = productDTO.toProduct();

        //Call the service layer to replace the product
        Product response = productService.replaceProduct(
                product,
                productId);

        //Return result

        return response.toProductDto();

    }

}
