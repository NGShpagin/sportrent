package ru.saschoolsport.promocode.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import ru.saschoolsport.promocode.entity.Promocode;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetPromocodesResponse {
    private List<PromocodeDto> data;
    private Pagination pagination;

    public static GetPromocodesResponse from(Page<Promocode> page) {
        return GetPromocodesResponse.builder()
                .data(page.getContent().stream().map(PromocodeDto::fromEntity).toList())
                .pagination(Pagination.from(page))
                .build();
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PromocodeDto {
        private UUID id;
        private String code;
        private Integer percent;
        private Boolean isActive;
        private LocalDate startDate;
        private LocalDate endDate;
        private UUID userId;

        private static PromocodeDto fromEntity(Promocode promocode) {
            return PromocodeDto.builder()
                    .id(promocode.getId())
                    .code(promocode.getCode())
                    .percent(promocode.getPercent())
                    .isActive(promocode.getIsActive())
                    .startDate(promocode.getStartDate())
                    .endDate(promocode.getEndDate())
                    .userId(promocode.getUserId())
                    .build();
        }
    }
}
