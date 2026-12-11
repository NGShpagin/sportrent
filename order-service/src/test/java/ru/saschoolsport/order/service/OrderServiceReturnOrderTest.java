package ru.saschoolsport.order.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import ru.saschoolsport.order.client.AuthzServiceClient;
import ru.saschoolsport.order.client.CartServiceClient;
import ru.saschoolsport.order.client.CatalogServiceClient;
import ru.saschoolsport.order.client.PromocodeServiceClient;
import ru.saschoolsport.order.client.UserServiceClient;
import ru.saschoolsport.order.dto.AccruePointsRequest;
import ru.saschoolsport.order.dto.AccruePointsResponse;
import ru.saschoolsport.order.dto.PermissionCheckResponse;
import ru.saschoolsport.order.exception.ForbiddenException;
import ru.saschoolsport.order.entity.Order;
import ru.saschoolsport.order.entity.OrderItem;
import ru.saschoolsport.order.entity.OrderStatus;
import ru.saschoolsport.order.repository.OrderItemRepository;
import ru.saschoolsport.order.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceReturnOrderTest {

    private static final UUID ORDER_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID OWNER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID STAFF_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");

    @Mock OrderRepository orderRepository;
    @Mock OrderItemRepository orderItemRepository;
    @Mock CartServiceClient cartServiceClient;
    @Mock CatalogServiceClient catalogServiceClient;
    @Mock PromocodeServiceClient promocodeServiceClient;
    @Mock UserServiceClient userServiceClient;
    @Mock AuthzServiceClient authzServiceClient;

    OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(
                orderRepository,
                orderItemRepository,
                cartServiceClient,
                catalogServiceClient,
                promocodeServiceClient,
                userServiceClient,
                authzServiceClient,
                new TransactionTemplate(new PlatformTransactionManager() {
                    @Override
                    public TransactionStatus getTransaction(TransactionDefinition definition) {
                        return new SimpleTransactionStatus();
                    }

                    @Override
                    public void commit(TransactionStatus status) {
                    }

                    @Override
                    public void rollback(TransactionStatus status) {
                    }
                }));
    }

    @Test
    void completeOrder_addsTheOvertimeAndSendsThePayableAmountForBonusPoints() {
        Order order = issuedOrder(Instant.now().minus(4, ChronoUnit.HOURS).minus(30, ChronoUnit.MINUTES));
        order.setAmountToPay(new BigDecimal("85.50"));
        OrderItem item = item();
        when(authzServiceClient.hasPermission(STAFF_ID, "order-service.orders.return"))
                .thenReturn(new PermissionCheckResponse(true));
        when(orderRepository.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.of(order));
        when(orderItemRepository.findAllByOrder_Id(ORDER_ID)).thenReturn(List.of(item));
        when(userServiceClient.accruePoints(org.mockito.ArgumentMatchers.eq(OWNER_ID), org.mockito.ArgumentMatchers.any()))
                .thenReturn(new AccruePointsResponse(12));

        service.completeOrder(ORDER_ID, STAFF_ID);

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.RETURNED);
        assertThat(order.getReturnedByEmployeeId()).isEqualTo(STAFF_ID);
        assertThat(order.getAddedPrice()).isEqualByComparingTo("40.00");
        assertThat(order.getAccruedPoints()).isEqualTo(12);
        assertThat(item.getReturnedQuantity()).isEqualTo(2);
        ArgumentCaptor<AccruePointsRequest> request = ArgumentCaptor.forClass(AccruePointsRequest.class);
        verify(userServiceClient).accruePoints(org.mockito.ArgumentMatchers.eq(OWNER_ID), request.capture());
        assertThat(request.getValue().getAmount()).isEqualByComparingTo("125.50");
        assertThat(request.getValue().getOrderId()).isEqualTo(ORDER_ID);
    }

    @Test
    void completeOrder_keepsThePlannedAmountWhenTheRentalIsNotLate() {
        Order order = issuedOrder(Instant.now().minus(30, ChronoUnit.MINUTES));
        order.setAmountToPay(new BigDecimal("85.50"));
        when(authzServiceClient.hasPermission(STAFF_ID, "order-service.orders.return"))
                .thenReturn(new PermissionCheckResponse(true));
        when(orderRepository.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.of(order));
        when(orderItemRepository.findAllByOrder_Id(ORDER_ID)).thenReturn(List.of(item()));
        when(userServiceClient.accruePoints(org.mockito.ArgumentMatchers.eq(OWNER_ID), org.mockito.ArgumentMatchers.any()))
                .thenReturn(new AccruePointsResponse(8));

        service.completeOrder(ORDER_ID, STAFF_ID);

        assertThat(order.getAddedPrice()).isEqualByComparingTo("0.00");
        ArgumentCaptor<AccruePointsRequest> request = ArgumentCaptor.forClass(AccruePointsRequest.class);
        verify(userServiceClient).accruePoints(org.mockito.ArgumentMatchers.eq(OWNER_ID), request.capture());
        assertThat(request.getValue().getAmount()).isEqualByComparingTo("85.50");
    }

    @Test
    void completeOrder_customerIsForbidden() {
        when(authzServiceClient.hasPermission(OWNER_ID, "order-service.orders.return"))
                .thenReturn(new PermissionCheckResponse(false));

        assertThatThrownBy(() -> service.completeOrder(ORDER_ID, OWNER_ID))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Only staff can return an order");
        verify(orderRepository, never()).findByIdForUpdate(ORDER_ID);
        verify(userServiceClient, never()).accruePoints(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    private static Order issuedOrder(Instant issuedAt) {
        Order order = new Order();
        order.setId(ORDER_ID);
        order.setUserId(OWNER_ID);
        order.setOrderStatus(OrderStatus.ISSUED);
        order.setActualIssuedAt(issuedAt);
        order.setPlannedRentalDurationHours(3);
        return order;
    }

    private static OrderItem item() {
        OrderItem item = new OrderItem();
        item.setPlannedQuantity(2);
        item.setIssuedQuantity(2);
        item.setItemInclude(Map.of("pricePerHour", new BigDecimal("10.00")));
        return item;
    }
}
