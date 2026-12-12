package com.koda.kodaweekly9.Repositories;

import java.util.List;
import java.util.Optional;

import com.koda.kodaweekly9.models.Category;

public interface CategoryRepository {
    List<Category> getAll();
    Optional<Category> findById(long id);
    List<Category> findAfter(long afterId, int limit);
    Category create(String categoryName);
    Optional<Category> update(Category category);
    boolean deleteById(long id);
}
