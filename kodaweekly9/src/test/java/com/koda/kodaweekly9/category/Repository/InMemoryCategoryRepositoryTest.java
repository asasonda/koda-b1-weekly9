package com.koda.kodaweekly9.category.Repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.koda.kodaweekly9.Exception.InvalidRequestException;
import com.koda.kodaweekly9.Repositories.InMemoryCategoryRepository;
import com.koda.kodaweekly9.models.Category;

public class InMemoryCategoryRepositoryTest {
    private InMemoryCategoryRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryCategoryRepository();
    }

    @Test
    void shouldReturnAllCategories() {
        List<Category> categories = repository.getAll();

        assertEquals(1, categories.size());
        assertEquals("Bug", categories.get(0).categoryName());
    }

    @Test
    void shouldFindCategoryById() {
        var result = repository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Bug", result.get().categoryName());
    }

    @Test
    void shouldReturnEmptyWhenCategoryNotFound() {
        var result = repository.findById(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldCreateCategory() {
        Category created = repository.create("Feature");

        assertEquals(2L, created.id());
        assertEquals("Feature", created.categoryName());
        assertEquals(2, repository.getAll().size());
    }

    @Test
    void shouldUpdateCategory() {
        Category updated = new Category(1L, "Improvement");

        var result = repository.update(updated);

        assertTrue(result.isPresent());
        assertEquals("Improvement", repository.findById(1L).get().categoryName());
    }

    @Test
    void shouldReturnEmptyWhenUpdatingNonExistingCategory() {
        Category category = new Category(999L, "Feature");

        var result = repository.update(category);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeleteCategory() {
        boolean deleted = repository.deleteById(1L);

        assertTrue(deleted);
        assertTrue(repository.findById(1L).isEmpty());
    }

    @Test
    void shouldReturnFalseWhenDeletingNonExistingCategory() {
        boolean deleted = repository.deleteById(999L);

        assertFalse(deleted);
    }

    @Test
    void shouldFindCategoriesAfterCursor() {
        repository.create("Feature");
        repository.create("Improvement");

        List<Category> result = repository.findAfter(1L, 10);

        assertEquals(2, result.size());
        assertEquals("Feature", result.get(0).categoryName());
        assertEquals("Improvement", result.get(1).categoryName());
    }

    @Test
    void shouldRejectInvalidPaginationParameters() {
        assertThrows(
                InvalidRequestException.class,
                () -> repository.findAfter(-1L, 10));

        assertThrows(
                InvalidRequestException.class,
                () -> repository.findAfter(0L, 0));

        assertThrows(
                InvalidRequestException.class,
                () -> repository.findAfter(0L, 102));
    }
}
