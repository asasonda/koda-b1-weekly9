package com.koda.kodaweekly9.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record Category(
    @Positive
    long id,

    @Size(max = 100)
    @NotBlank
    String categoryName
) {}
