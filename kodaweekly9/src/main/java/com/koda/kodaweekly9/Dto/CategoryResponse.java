package com.koda.kodaweekly9.Dto;

import com.koda.kodaweekly9.models.Category;

public record CategoryResponse(
    long id,
    String categoryName
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
            category.id(),
            category.categoryName()
        );
    }
}
