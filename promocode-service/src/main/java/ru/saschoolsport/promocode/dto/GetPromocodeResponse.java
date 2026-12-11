package ru.saschoolsport.promocode.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.saschoolsport.promocode.entity.Promocode;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetPromocodeResponse {
    private UUID id;
    private String code;
    private Integer percent;
    private Boolean isActive;
    private LocalDate startDate;
    private LocalDate endDate;
    private UUID userId;
    private Integer maxTotalUsers;
    private Map<String, Object> conditions;
    private long usedCount;
    private Instant createdAt;
    private Instant updatedAt;

    public static GetPromocodeResponse from(Promocode promocode, long usedCount) {
        return GetPromocodeResponse.builder()
                .id(promocode.getId())
                .code(promocode.getCode())
                .percent(promocode.getPercent())
                .isActive(promocode.getIsActive())
                .startDate(promocode.getStartDate())
                .endDate(promocode.getEndDate())
                .userId(promocode.getUserId())
                .maxTotalUsers(promocode.getMaxTotalUsers())
                .conditions(promocode.getConditions())
                .usedCount(usedCount)
                .createdAt(promocode.getCreatedAt())
                .updatedAt(promocode.getUpdatedAt())
                .build();
    }
}
