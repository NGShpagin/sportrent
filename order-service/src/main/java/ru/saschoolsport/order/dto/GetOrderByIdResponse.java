package ru.saschoolsport.order.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("user_id")
    private UUID userId;

    @JsonProperty("customer_name")
    private String customerName;

    @JsonProperty("customer_phone")
    private String customerPhone;

    @JsonProperty("pickup_point_id")
    private UUID pickupPointId;

    @JsonProperty("order_status")
    private OrderStatus orderStatus;

    @JsonProperty("planned_rent_start_date")
    private LocalDate plannedRentStartDate;

    @JsonProperty("planned_rental_duration_hours")
    private Integer plannedRentalDurationHours;

    @JsonProperty("actual_issued_at")
    private Instant actualIssuedAt;

    @JsonProperty("issued_by_employee_id")
    private UUID issuedByEmployeeId;

    @JsonProperty("fixed_total_price")
    private BigDecimal fixedTotalPrice;

    @JsonProperty("discount_amount")
    private BigDecimal discountAmount;

    @JsonProperty("used_points")
    private Integer usedPoints;

    @JsonProperty("amount_to_pay")
    private BigDecimal amountToPay;

    @JsonProperty("accrued_points")
    private Integer accruedPoints;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("items")
    private List<OrderItemDto> items;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemDto {
        @JsonProperty("catalog_model_item_id")
        private UUID catalogModelItemId;

        @JsonProperty("planned_quantity")
        private Integer plannedQuantity;

        @JsonProperty("issued_quantity")
        private Integer issuedQuantity;

        @JsonProperty("returned_quantity")
        private Integer returnedQuantity;

        @JsonProperty("item_include")
        private CatalogItemDto itemInclude;
    }
}
