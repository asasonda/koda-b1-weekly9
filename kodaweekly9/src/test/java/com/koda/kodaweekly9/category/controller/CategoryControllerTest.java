package com.koda.kodaweekly9.category.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.koda.kodaweekly9.Dto.CategoryRequest;
import com.koda.kodaweekly9.Services.CategoryService;
import com.koda.kodaweekly9.controllers.CategoryController;
import com.koda.kodaweekly9.models.Category;

import tools.jackson.databind.ObjectMapper;

public class CategoryControllerTest {
    private MockMvc mockMvc;
    private CategoryService service;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        service = mock(CategoryService.class);
        objectMapper = new ObjectMapper();

        CategoryController controller = new CategoryController(service);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setValidator(validator)
                .build();
    }

    @Test
    void shouldReturnAllCategories() throws Exception {
        when(service.getAll()).thenReturn(
                List.of(new Category(1L, "Bug"))
        );

        mockMvc.perform(get("/api/v1/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].categoryName").value("Bug"));
    }

    @Test
    void shouldReturnCategoryById() throws Exception {
        when(service.findById(1L))
                .thenReturn(Optional.of(new Category(1L, "Bug")));

        mockMvc.perform(get("/api/v1/category/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.categoryName").value("Bug"));
    }

    @Test
    void shouldReturnNotFoundWhenCategoryDoesNotExist() throws Exception {
        when(service.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/category/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateCategory() throws Exception {
        CategoryRequest request = new CategoryRequest("Feature");

        when(service.create(request))
                .thenReturn(new Category(2L, "Feature"));

        mockMvc.perform(post("/api/v1/category")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.categoryName").value("Feature"));
    }

    @Test
    void shouldRejectInvalidCreateRequest() throws Exception {
        CategoryRequest request = new CategoryRequest("");

        mockMvc.perform(post("/api/v1/category")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldUpdateCategory() throws Exception {
        CategoryRequest request = new CategoryRequest("Improvement");

        when(service.update(1L, request))
                .thenReturn(Optional.of(new Category(1L, "Improvement")));

        mockMvc.perform(put("/api/v1/category/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.categoryName").value("Improvement"));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingCategory() throws Exception {
        CategoryRequest request = new CategoryRequest("Improvement");

        when(service.update(99L, request)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/category/99")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteCategory() throws Exception {
        when(service.deleteById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/category/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingCategory() throws Exception {
        when(service.deleteById(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/category/99"))
                .andExpect(status().isNotFound());
    }
}
