package com.koda.kodaweekly9.Services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodaweekly9.Dto.CategoryRequest;
import com.koda.kodaweekly9.Exception.DuplicateException;
import com.koda.kodaweekly9.Exception.InvalidRequestException;
import com.koda.kodaweekly9.Repositories.CategoryRepository;
import com.koda.kodaweekly9.common.aspect.TrackExecutionTime;
import com.koda.kodaweekly9.models.Category;
import com.koda.kodaweekly9.models.Ticket;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository repository;

    public Optional<Category> findByIdViaSelfInvocation(long id){
        return this.findById(id);
    }
    
    @TrackExecutionTime
    public List<Category> getAll() {
        return repository.getAll();
    }
    
    @TrackExecutionTime
    public Optional<Category> findById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Category ID harus lebih dari 0");
        }
        return repository.findById(id);
    }

    @TrackExecutionTime
    public Category create(CategoryRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Category request is required");
        }

        boolean duplicate = repository.getAll()
                .stream()
                .anyMatch(category -> category.categoryName().equalsIgnoreCase(request.categoryName()));

        if (duplicate) {
            throw new DuplicateException("Category name already exists");
        }
        return repository.create(request.categoryName());
    }

    @TrackExecutionTime
    public Optional<Category> update(long id, CategoryRequest request) {
        if (id <= 0) {
            throw new InvalidRequestException("Category ID harus lebih dari 0");
        }

        if (request == null) {
            throw new InvalidRequestException("Category request is required");
        }

        Optional<Category> existing = repository.findById(id);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        boolean duplicate = repository.getAll()
                .stream()
                .anyMatch(category ->
                        category.id() != id &&
                        category.categoryName().equalsIgnoreCase(request.categoryName()));

        if (duplicate) {
            throw new DuplicateException("Category name already exists");
        }

        Category replacement = new Category(
                id,
                request.categoryName()
        );

        return repository.update(replacement);
    }

    @TrackExecutionTime
    public boolean deleteById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Category ID must be greater than 0");
        }
        return repository.deleteById(id);
    }
}
