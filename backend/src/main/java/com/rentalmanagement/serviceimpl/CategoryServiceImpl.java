package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.dto.request.CategoryRequest;
import com.rentalmanagement.dto.response.CategoryResponse;
import com.rentalmanagement.entity.Category;
import com.rentalmanagement.exception.BadRequestException;
import com.rentalmanagement.exception.DuplicateResourceException;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.repository.AssetRepository;
import com.rentalmanagement.repository.CategoryRepository;
import com.rentalmanagement.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final AssetRepository assetRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, AssetRepository assetRepository) {
        this.categoryRepository = categoryRepository;
        this.assetRepository = assetRepository;
    }

    @Override
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName()))
            throw new DuplicateResourceException("Category already exists: " + request.getName());
        Category category = Category.builder()
            .name(request.getName()).description(request.getDescription())
            .iconUrl(request.getIconUrl()).build();
        return toResponse(categoryRepository.save(category));
    }

    @Override
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findById(id);
        categoryRepository.findByName(request.getName())
            .filter(c -> !c.getId().equals(id))
            .ifPresent(c -> { throw new DuplicateResourceException("Category name already exists"); });
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setIconUrl(request.getIconUrl());
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllActive() {
        return categoryRepository.findByActiveTrue().stream().map(this::toResponse).toList();
    }

    @Override
    public void toggleActive(Long id) {
        Category category = findById(id);
        category.setActive(!category.isActive());
        categoryRepository.save(category);
    }

    @Override
    public void delete(Long id) {
        Category category = findById(id);
        if (assetRepository.countByCategoryId(id) > 0)
            throw new BadRequestException("Cannot delete category with existing assets");
        categoryRepository.delete(category);
    }

    private Category findById(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    private CategoryResponse toResponse(Category c) {
        return CategoryResponse.builder()
            .id(c.getId()).name(c.getName()).description(c.getDescription())
            .iconUrl(c.getIconUrl()).active(c.isActive())
            .assetCount(assetRepository.countByCategoryId(c.getId()))
            .createdAt(c.getCreatedAt()).build();
    }
}
