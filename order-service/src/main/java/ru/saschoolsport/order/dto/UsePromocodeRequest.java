package ru.saschoolsport.order.dto;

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
    private String code;
    private UUID userId;
    private List<Line> lines;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Line {
        private UUID lineId;
        private UUID modelId;
        private UUID categoryId;
        private Integer quantity;
        private BigDecimal lineAmount;
    }
}
