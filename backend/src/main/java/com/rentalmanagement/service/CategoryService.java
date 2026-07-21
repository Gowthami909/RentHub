package com.rentalmanagement.service;

import com.rentalmanagement.dto.request.CategoryRequest;
import com.rentalmanagement.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse create(CategoryRequest request);
    CategoryResponse update(Long id, CategoryRequest request);
    CategoryResponse getById(Long id);
    List<CategoryResponse> getAll();
    List<CategoryResponse> getAllActive();
    void toggleActive(Long id);
    void delete(Long id);
}
