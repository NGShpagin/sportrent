package ru.saschoolsport.promocode.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsePromocodeRequest {

    @NotBlank(message = "code is required")
    private String code;

    @NotNull(message = "userId is required")
    private UUID userId;

    @NotEmpty(message = "lines are required")
    @Valid
    private List<Line> lines;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Line {
        @NotNull(message = "lineId is required")
        private UUID lineId;

        @NotNull(message = "modelId is required")
        private UUID modelId;

        @NotNull(message = "categoryId is required")
        private UUID categoryId;

        @NotNull(message = "quantity is required")
        @Min(value = 1, message = "quantity must be positive")
        private Integer quantity;

        @NotNull(message = "lineAmount is required")
        @DecimalMin(value = "0.00", message = "lineAmount must be non-negative")
        private BigDecimal lineAmount;
    }
}
