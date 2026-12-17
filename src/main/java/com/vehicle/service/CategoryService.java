package com.vehicle.service;

import com.vehicle.dto.CategoryDto;
import com.vehicle.exception.DuplicateResourceException;
import com.vehicle.exception.ResourceNotFoundException;
import com.vehicle.model.VehicleCategory;
import com.vehicle.repository.VehicleCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final VehicleCategoryRepository categoryRepository;

    public CategoryService(VehicleCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream().map(this::mapToDto).toList();
    }

    public CategoryDto createCategory(CategoryDto dto) {
        if (categoryRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new DuplicateResourceException("Category '" + dto.getName() + "' already exists.");
        }
        VehicleCategory category = new VehicleCategory(
                dto.getName().trim(),
                dto.getDescription(),
                dto.getBaseMaintenanceRate() != null ? dto.getBaseMaintenanceRate() : 1500.0
        );
        category.setActive(dto.isActive());
        return mapToDto(categoryRepository.save(category));
    }

    public CategoryDto updateCategory(Long id, CategoryDto dto) {
        VehicleCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        if (!category.getName().equalsIgnoreCase(dto.getName().trim())
                && categoryRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new DuplicateResourceException("Category '" + dto.getName() + "' already exists.");
        }
        category.setName(dto.getName().trim());
        category.setDescription(dto.getDescription());
        if (dto.getBaseMaintenanceRate() != null) {
            category.setBaseMaintenanceRate(dto.getBaseMaintenanceRate());
        }
        category.setActive(dto.isActive());
        return mapToDto(categoryRepository.save(category));
    }

    public void deleteCategory(Long id) {
        VehicleCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        categoryRepository.delete(category);
    }

    private CategoryDto mapToDto(VehicleCategory c) {
        CategoryDto dto = new CategoryDto();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setDescription(c.getDescription());
        dto.setBaseMaintenanceRate(c.getBaseMaintenanceRate());
        dto.setActive(c.isActive());
        return dto;
    }
}
