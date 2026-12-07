package com.koda.kodaweekly9.models;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record Category(
    @Positive
    @Column(nullable = false)
    long id,

    @Size(max = 100)
    @Column(nullable = false)
    String categoryName
) {}
