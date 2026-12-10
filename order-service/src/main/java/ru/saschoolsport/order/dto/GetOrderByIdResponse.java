package ru.saschoolsport.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.saschoolsport.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetOrderByIdResponse {

    private String orderId;

    private UUID userId;

    private String customerName;

    private String customerPhone;

    private UUID pickupPointId;

    private OrderStatus orderStatus;

    private LocalDate plannedRentStartDate;

    private Integer plannedRentalDurationHours;

    private Instant actualIssuedAt;

    private UUID issuedByEmployeeId;

    private BigDecimal fixedTotalPrice;

    private BigDecimal discountAmount;

    private Integer usedPoints;

    private BigDecimal amountToPay;

    private Integer accruedPoints;

    private Instant createdAt;

    private Instant updatedAt;

    private List<OrderItemDto> items;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemDto {
        private UUID catalogModelItemId;

        private Integer plannedQuantity;

        private Integer issuedQuantity;

        private Integer returnedQuantity;

        private CatalogItemDto itemInclude;
    }
}
