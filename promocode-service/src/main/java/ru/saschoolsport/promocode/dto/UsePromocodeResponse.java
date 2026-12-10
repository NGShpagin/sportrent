package ru.saschoolsport.promocode.dto;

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
public class UsePromocodeResponse {
    private UUID promocodeId;
    private Integer percent;
    private BigDecimal discountAmount;
    private List<Line> lines;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Line {
        private UUID lineId;
        private BigDecimal discountAmount;
    }
}
