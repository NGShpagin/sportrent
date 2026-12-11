package ru.saschoolsport.promocode.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePromocodeRequest {
    @NotBlank(message = "code is required")
    @Size(max = 24, message = "code must be at most 24 characters")
    private String code;

    @NotNull(message = "startDate is required")
    private LocalDate startDate;

    @NotNull(message = "endDate is required")
    private LocalDate endDate;

    private UUID userId;

    @NotNull(message = "percent is required")
    @Min(value = 0, message = "percent must be between 0 and 100")
    @Max(value = 100, message = "percent must be between 0 and 100")
    private Integer percent;

    @NotNull(message = "isActive is required")
    private Boolean isActive;

    @Min(value = 1, message = "maxTotalUsers must be positive")
    private Integer maxTotalUsers;

    @NotNull(message = "conditions is required")
    @Valid
    private Conditions conditions;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Conditions {
        @Min(value = 1, message = "itemCount must be positive")
        private Integer itemCount;

        @DecimalMin(value = "0.01", message = "minSum must be positive")
        private BigDecimal minSum;
        private UUID categoryIds;
    }
}
