package com.koda.kodaweekly9.Dto;

import java.util.List;

public record TicketSearchPageResponse(
    List<TicketResponse> items,
    long totalElements,
    int totalPages,
    int page,
    int size
) {}