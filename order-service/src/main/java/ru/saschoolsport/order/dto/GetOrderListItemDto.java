package ru.saschoolsport.order.dto;

import lombok.*;
import ru.saschoolsport.order.entity.Order;
import ru.saschoolsport.order.entity.OrderStatus;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetOrderListItemDto {
    private UUID id;
    private OrderStatus orderStatus;
    private Instant createdAt;
    private Instant updatedAt;

    public static GetOrderListItemDto fromEntity(Order order) {
        return GetOrderListItemDto.builder()
                .id(order.getId())
                .orderStatus(order.getOrderStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
