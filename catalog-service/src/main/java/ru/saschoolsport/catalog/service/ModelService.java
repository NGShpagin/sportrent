package ru.saschoolsport.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.saschoolsport.catalog.dto.GetModelsInfoInternalResponse;
import ru.saschoolsport.catalog.entity.Model;
import ru.saschoolsport.catalog.repository.ModelRepository;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModelService {

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of("name");

    private final ModelRepository modelRepository;

    @Transactional(readOnly = true)
    public Page<Model> getModels(int page, int size, String sortBy, String sortDir) {
        if (page < 1) {
            throw new IllegalArgumentException("page must be >= 1 (1-indexed)");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }
        Sort.Direction direction = Sort.Direction.fromOptionalString(sortDir)
                .orElseThrow(() -> new IllegalArgumentException("sort_dir must be 'asc' or 'desc'"));

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(direction, resolveSortProperty(sortBy)));
        return modelRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public GetModelsInfoInternalResponse getModelsInternal(List<UUID> modelIds) {
        if (modelIds == null || modelIds.isEmpty()) {
            return GetModelsInfoInternalResponse.from(List.of(), List.of());
        }

        List<UUID> requested = modelIds.stream().filter(Objects::nonNull).distinct().toList();
        if (requested.isEmpty()) {
            return GetModelsInfoInternalResponse.from(List.of(), List.of());
        }

        Map<UUID, Model> foundById = modelRepository.findActiveByIds(requested).stream()
                .collect(Collectors.toMap(Model::getId, Function.identity()));
        List<Model> found = requested.stream()
                .map(foundById::get)
                .filter(Objects::nonNull)
                .toList();
        List<UUID> notFound = requested.stream()
                .filter(id -> !foundById.containsKey(id))
                .toList();
        return GetModelsInfoInternalResponse.from(found, notFound);
    }

    private String resolveSortProperty(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return "name";
        }
        if (ALLOWED_SORT_PROPERTIES.contains(sortBy)) {
            return sortBy;
        }
        String camelCase = toCamelCase(sortBy);
        if (ALLOWED_SORT_PROPERTIES.contains(camelCase)) {
            return camelCase;
        }
        throw new IllegalArgumentException(
                "Invalid sort property: " + sortBy + ". Allowed: " + ALLOWED_SORT_PROPERTIES);
    }

    private static String toCamelCase(String snakeCase) {
        if (!snakeCase.contains("_")) {
            return snakeCase;
        }
        StringBuilder result = new StringBuilder();
        boolean upperNext = false;
        for (char ch : snakeCase.toCharArray()) {
            if (ch == '_') {
                upperNext = true;
            } else if (upperNext) {
                result.append(Character.toUpperCase(ch));
                upperNext = false;
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    private Sort sanitizeSort(Sort sort) {
        if (sort.isUnsorted()) {
            return Sort.by(Sort.Direction.ASC, "name");
        }
        for (Sort.Order order : sort) {
            if (!ALLOWED_SORT_PROPERTIES.contains(order.getProperty())) {
                throw new IllegalArgumentException(
                        "Invalid sort property: " + order.getProperty()
                                + ". Allowed: " + ALLOWED_SORT_PROPERTIES);
            }
        }
        return sort;
    }
}
