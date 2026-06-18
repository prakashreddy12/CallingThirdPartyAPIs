package com.productcatalogservice.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.productcatalogservice.dtos.SortParam;
import com.productcatalogservice.dtos.SortType;
import com.productcatalogservice.models.Product;

@Service
public class SearchService implements ISearchService {

	@Override
	public Page<Product> searchProducts(String query, Integer page, Integer pageSize, List<SortParam> sortParams) {
		// TODO Auto-generated method stub
		Sort sort = Sort.unsorted();
		if(sortParams != null && !sortParams.isEmpty()) {
			sort = Sort.by(sortParams.get(0).getParameterName()).ascending();
		}else{
			sort = Sort.by(sortParams.get(0).getParameterName()).descending();
		}
		for(int i=1;i<sortParams.size();i++) {
			if(sortParams.get(i).getParameterName().equals(SortType.ASC)) {
				sort = sort.and(Sort.by(sortParams.get(i).getParameterName()).ascending());
			}else {
				sort = sort.and(Sort.by(sortParams.get(i).getParameterName()).descending());
			}
		}
		return null;
	}
	
}
