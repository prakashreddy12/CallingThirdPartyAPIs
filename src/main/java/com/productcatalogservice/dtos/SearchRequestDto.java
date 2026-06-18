package com.productcatalogservice.dtos;

import java.util.List;

public class SearchRequestDto {
	private String query;
	private Integer page;
	private Integer pageSize;
	private List<SortParam> sortParams;
	public String getQuery() {
		return query;
	}
	public void setQuery(String query) {
		this.query = query;
	}
	public Integer getPage() {
		return page;
	}
	public void setPage(Integer page) {
		this.page = page;
	}
	public Integer getPageSize() {
		return pageSize;
	}
	public void setPageSize(Integer pageSize) {
		this.pageSize = pageSize;
	}
	public List<SortParam> getSortParams() {
		return sortParams;
	}
	public void setSortParams(List<SortParam> sortParams) {
		this.sortParams = sortParams;
	}
	
}
