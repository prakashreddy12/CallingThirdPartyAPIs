package com.productcatalogservice.services;

import java.util.List;

import org.springframework.data.domain.Page;

import com.productcatalogservice.dtos.SortParam;
import com.productcatalogservice.models.Product;

public interface ISearchService {
	Page<Product> searchProducts(String query, Integer page, Integer pageSize, List<SortParam> sortParams);
}
