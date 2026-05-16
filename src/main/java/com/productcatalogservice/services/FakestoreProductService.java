package com.productcatalogservice.services;

import com.productcatalogservice.clients.FakestoreAPIClient;
import com.productcatalogservice.dtos.FakestoreProductDto;
import com.productcatalogservice.exceptions.ProductNotExistException;
import com.productcatalogservice.models.Product;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class FakestoreProductService implements IProductService {

    @Autowired
    private FakestoreAPIClient fakestoreAPIClient;

    @Override
    public List<Product> getAllProducts() {
        
        List<Product> products = new ArrayList<>();

        ResponseEntity<FakestoreProductDto[]> fakestoreProductDtos = fakestoreAPIClient.requestForEntity(
                HttpMethod.GET,
                "https://fakestoreapi.com/products",
                null,
                FakestoreProductDto[].class
        );

        if (fakestoreProductDtos.getBody() != null &&
                fakestoreProductDtos.getStatusCode().equals(HttpStatusCode.valueOf(200))) {
            for (FakestoreProductDto fakestoreProductDto : fakestoreProductDtos.getBody()) {
                products.add(fakestoreProductDto.toProduct());
            }
            return products;
        }
        return null;
    }

    @Override
    public Product getProductById(Long id) throws ProductNotExistException {

        ResponseEntity<FakestoreProductDto> fakestoreProductDto = fakestoreAPIClient.requestForEntity(
                HttpMethod.GET,
                "https://fakestoreapi.com/products/{id}",
                null,
                FakestoreProductDto.class,
                id
        );
        /*
        Convert the fakestoreProductDto to Product and return
        Map fakestoreProductDto to Product
         */
        if (fakestoreProductDto.getStatusCode().equals(HttpStatusCode.valueOf(200))) {
            if (fakestoreProductDto.getBody() != null) {
                return fakestoreProductDto.getBody().toProduct();
            } else {
                throw new ProductNotExistException("Product with id " + id + " does not exist");
            }
        } else {
            throw new ProductNotExistException("Product with id " + id + " does not exist");
        }
    }

    @Override
    public Product createProduct(Product product) {
        return null;
    }

    /*
    product object {}
    After replace, i'll get back the same product
     */
    @Override
    public Product replaceProduct(Product newProduct, Long id) { //Inside our business logic, we can deal in models/entities
        ResponseEntity<FakestoreProductDto> response = fakestoreAPIClient.requestForEntity(
                HttpMethod.PUT,
                "https://fakestoreapi.com/products/{id}",
                newProduct.toFakestoreProductDto(), //FakestoreProductDTO
                FakestoreProductDto.class,
                id
        );

        if (response.getBody() != null &&
                response.getStatusCode().equals(HttpStatusCode.valueOf(200))) {
            return response.getBody().toProduct();
        }

        return null;
    }

	@Override
	public Boolean deleteProductById(Long id) {
		ResponseEntity<FakestoreProductDto> response = fakestoreAPIClient.requestForEntity(
		    HttpMethod.DELETE, 
		    "https://fakestoreapi.com/products/{id}",
		    null,
		    FakestoreProductDto.class, 
		    id
				);
		return response.getBody()!=null && response.getStatusCode().is2xxSuccessful();
	}
}