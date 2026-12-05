package ru.saschoolsport.catalog.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.saschoolsport.catalog.dto.GetCategoriesResponse;
import ru.saschoolsport.catalog.service.CategoryService;

import java.util.UUID;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/v1/categories")
    public ResponseEntity<GetCategoriesResponse> getCategories(
            @RequestHeader(value = "X-User-Id") UUID userId,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort_by", defaultValue = "name") String sortBy,
            @RequestParam(value = "sort_dir", defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(GetCategoriesResponse.from(
                categoryService.getCategories(page, size, sortBy, sortDir)));
    }

    @GetMapping("/v1/internal/categories")
    public ResponseEntity<GetCategoriesResponse> getCategoriesInternal(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort_by", defaultValue = "name") String sortBy,
            @RequestParam(value = "sort_dir", defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(GetCategoriesResponse.from(
                categoryService.getCategories(page, size, sortBy, sortDir)));
    }
}
