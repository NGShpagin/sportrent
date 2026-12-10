package ru.saschoolsport.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.saschoolsport.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderResponse {
    private UUID orderId;
    private String orderNumber;
    private OrderStatus orderStatus;
    private BigDecimal fixedTotalPrice;
    private BigDecimal discountAmount;
    private Integer usedPoints;
    private BigDecimal amountToPay;
    private UUID promocodeId;
}
