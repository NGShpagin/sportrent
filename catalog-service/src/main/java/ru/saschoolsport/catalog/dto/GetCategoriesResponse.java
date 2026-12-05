package ru.saschoolsport.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import ru.saschoolsport.catalog.entity.Category;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetCategoriesResponse {

    private List<CategoryDto> data;
    private Pagination pagination;

    public static GetCategoriesResponse from(Page<Category> page) {
        return GetCategoriesResponse.builder()
                .data(page.getContent().stream().map(CategoryDto::fromEntity).toList())
                .pagination(Pagination.from(page))
                .build();
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryDto {
        private UUID id;
        private String name;

        private static CategoryDto fromEntity(Category category) {
            return CategoryDto.builder()
                    .id(category.getId())
                    .name(category.getName())
                    .build();
        }
    }
}
