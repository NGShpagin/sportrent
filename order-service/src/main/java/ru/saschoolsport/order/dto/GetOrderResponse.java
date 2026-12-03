package ru.saschoolsport.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import ru.saschoolsport.order.entity.Order;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetOrderResponse {

    private List<GetOrderListItemDto> data;
    private Pagination pagination;

    public static GetOrderResponse from(Page<Order> page) {
        return GetOrderResponse.builder()
                .data(page.getContent().stream().map(GetOrderListItemDto::fromEntity).toList())
                .pagination(Pagination.from(page))
                .build();
    }
}
