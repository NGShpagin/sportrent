package ru.saschoolsport.order.dto;

import lombok.*;
import org.springframework.data.domain.Page;
import ru.saschoolsport.order.entity.Order;
import ru.saschoolsport.order.entity.OrderStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetOrdersResponse {

    private List<OrderDto> data;
    private Pagination pagination;

    public static GetOrdersResponse from(Page<Order> page) {
        return GetOrdersResponse.builder()
                .data(page.getContent().stream().map(OrderDto::fromEntity).toList())
                .pagination(Pagination.from(page))
                .build();
    }

    @Getter
    @Builder
    private static class OrderDto {
        private UUID id;
        private OrderStatus orderStatus;
        private Instant createdAt;
        private Instant updatedAt;

        private static OrderDto fromEntity(Order order) {
            return OrderDto.builder()
                    .id(order.getId())
                    .orderStatus(order.getOrderStatus())
                    .createdAt(order.getCreatedAt())
                    .updatedAt(order.getUpdatedAt())
                    .build();
        }
    }
}
