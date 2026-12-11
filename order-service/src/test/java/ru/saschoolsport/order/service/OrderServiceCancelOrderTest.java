package ru.saschoolsport.order.service;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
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
import ru.saschoolsport.order.dto.ReleasePromocodeRequest;
import ru.saschoolsport.order.dto.RestorePointsRequest;
import ru.saschoolsport.order.entity.Order;
import ru.saschoolsport.order.entity.OrderStatus;
import ru.saschoolsport.order.exception.ForbiddenException;
import ru.saschoolsport.order.repository.OrderItemRepository;
import ru.saschoolsport.order.repository.OrderRepository;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceCancelOrderTest {

    private static final UUID ORDER_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID OWNER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID OTHER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID PROMO_ID = UUID.fromString("70000000-0000-4000-8000-000000000002");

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
    void cancelOrder_releasesThePromocodeRestoresPointsAndMarksTheReservationCancelled() {
        Order order = reservedOrder();
        order.setPromocodeId(PROMO_ID);
        order.setUsedPoints(54);
        when(orderRepository.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.of(order));

        service.cancelOrder(ORDER_ID, OWNER_ID);

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.CANCELLED);
        ArgumentCaptor<ReleasePromocodeRequest> promo = ArgumentCaptor.forClass(ReleasePromocodeRequest.class);
        verify(promocodeServiceClient).releasePromocode(promo.capture());
        assertThat(promo.getValue().getPromocodeId()).isEqualTo(PROMO_ID);
        assertThat(promo.getValue().getUserId()).isEqualTo(OWNER_ID);
        ArgumentCaptor<RestorePointsRequest> points = ArgumentCaptor.forClass(RestorePointsRequest.class);
        verify(userServiceClient).restorePoints(org.mockito.ArgumentMatchers.eq(OWNER_ID), points.capture());
        assertThat(points.getValue().getPoints()).isEqualTo(54);
        assertThat(points.getValue().getOrderId()).isEqualTo(ORDER_ID);
    }

    @Test
    void cancelOrder_alreadyCancelledDoesNotReleaseAnythingAgain() {
        Order order = reservedOrder();
        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setPromocodeId(PROMO_ID);
        order.setUsedPoints(10);
        when(orderRepository.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.of(order));

        service.cancelOrder(ORDER_ID, OWNER_ID);

        verifyNoInteractions(promocodeServiceClient, userServiceClient);
    }

    @Test
    void cancelOrder_issuedOrderIsAConflict() {
        Order order = reservedOrder();
        order.setOrderStatus(OrderStatus.ISSUED);
        when(orderRepository.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.cancelOrder(ORDER_ID, OWNER_ID))
                .isInstanceOf(EntityExistsException.class)
                .hasMessage("Only a reserved order can be cancelled");
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.ISSUED);
        verify(promocodeServiceClient, never()).releasePromocode(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void cancelOrder_anotherUsersOrderIsForbidden() {
        when(orderRepository.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.of(reservedOrder()));

        assertThatThrownBy(() -> service.cancelOrder(ORDER_ID, OTHER_ID))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Order belongs to another user");
        verifyNoInteractions(promocodeServiceClient, userServiceClient);
    }

    @Test
    void cancelOrder_missingOrderIsNotFound() {
        when(orderRepository.findByIdForUpdate(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancelOrder(ORDER_ID, OWNER_ID))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Order not found");
    }

    private static Order reservedOrder() {
        Order order = new Order();
        order.setId(ORDER_ID);
        order.setUserId(OWNER_ID);
        order.setOrderStatus(OrderStatus.RESERVED);
        order.setUsedPoints(0);
        return order;
    }
}
