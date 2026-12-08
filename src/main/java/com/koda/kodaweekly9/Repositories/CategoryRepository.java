package com.koda.kodaweekly9.Repositories;

import java.util.List;
import java.util.Optional;

import com.koda.kodaweekly9.models.Category;

public interface CategoryRepository {
    List<Category> getAll();
    Optional<Category> getById(Category category);
    List<Category> findAfter(long afterId, int limit);
}
