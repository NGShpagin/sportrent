package ru.saschoolsport.order.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.saschoolsport.order.dto.CatalogItemDto;
import ru.saschoolsport.order.dto.GetOrderByIdResponse;
import ru.saschoolsport.order.entity.Order;
import ru.saschoolsport.order.entity.OrderItem;
import ru.saschoolsport.order.repository.OrderRepository;
import ru.saschoolsport.order.repository.OrderItemRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of(
            "createdAt", "updatedAt"
    );

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Transactional(readOnly = true)
    public Page<Order> getOrders(int page, int size, String sortBy, String sortDir) {
        return orderRepository.findAll(pageable(page, size, sortBy, sortDir));
    }

    @Transactional(readOnly = true)
    public Page<Order> getMyOrders(UUID userId, int page, int size, String sortBy, String sortDir) {
        return orderRepository.findAllByUserId(userId, pageable(page, size, sortBy, sortDir));
    }

    @Transactional(readOnly = true)
    public GetOrderByIdResponse getOrderById(UUID orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        List<OrderItem> orderItems = orderItemRepository.findAllByOrder_Id(orderId);

        List<GetOrderByIdResponse.OrderItemDto> items = orderItems.stream().map(item ->
                GetOrderByIdResponse.OrderItemDto.builder()
                        .catalogModelItemId(item.getCatalogModelId())
                        .plannedQuantity(item.getPlannedQuantity())
                        .issuedQuantity(item.getIssuedQuantity() == null ? 0 : item.getIssuedQuantity())
                        .returnedQuantity(item.getReturnedQuantity() == null ? 0 : item.getReturnedQuantity())
                        .itemInclude(toCatalogItem(item.getItemInclude()))
                        .build()
        ).toList();

        return GetOrderByIdResponse.builder()
                .orderId(order.getOrderNumber())
                .userId(order.getUserId())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .pickupPointId(order.getPickupPointId())
                .orderStatus(order.getOrderStatus())
                .plannedRentStartDate(order.getPlannedRentStartDate())
                .plannedRentalDurationHours(order.getPlannedRentalDurationHours())
                .actualIssuedAt(order.getActualIssuedAt())
                .issuedByEmployeeId(order.getIssuedByEmployeeId())
                .fixedTotalPrice(order.getFixedTotalPrice())
                .discountAmount(safeBigDecimal(order.getDiscountAmount()))
                .usedPoints(order.getUsedPoints() == null ? 0 : order.getUsedPoints())
                .amountToPay(safeBigDecimal(order.getAmountToPay()))
                .accruedPoints(order.getAccruedPoints() == null ? 0 : order.getAccruedPoints())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(items)
                .build();
    }

    private static CatalogItemDto toCatalogItem(Map<String, Object> include) {
        if (include == null || include.isEmpty()) {
            return new CatalogItemDto(null, null);
        }
        return new CatalogItemDto(
                textValue(include),
                decimalValue(include));
    }

    private static String textValue(Map<String, Object> include) {
        for (String key : new String[]{"item_name", "itemName"}) {
            Object value = include.get(key);
            if (value != null) {
                return value.toString();
            }
        }
        return null;
    }

    private static BigDecimal decimalValue(Map<String, Object> include) {
        for (String key : new String[]{"price_per_hour", "pricePerHour"}) {
            Object value = include.get(key);
            if (value instanceof BigDecimal decimal) {
                return decimal;
            }
            if (value instanceof Number number) {
                return new BigDecimal(number.toString());
            }
            if (value instanceof String text && !text.isBlank()) {
                return new BigDecimal(text);
            }
        }
        return null;
    }

    private static BigDecimal safeBigDecimal(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private Pageable pageable(int page, int size, String sortBy, String sortDir) {
        if (page < 1) {
            throw new IllegalArgumentException("page must be >= 1 (1-indexed)");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }
        Sort.Direction direction = Sort.Direction.fromOptionalString(sortDir)
                .orElseThrow(() -> new IllegalArgumentException("sort_dir must be 'asc' or 'desc'"));
        return PageRequest.of(page - 1, size, Sort.by(direction, resolveSortProperty(sortBy)));
    }

    private String resolveSortProperty(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return "updatedAt";
        }
        if (ALLOWED_SORT_PROPERTIES.contains(sortBy)) {
            return sortBy;
        }
        String camelCase = toCamelCase(sortBy);
        if (ALLOWED_SORT_PROPERTIES.contains(camelCase)) {
            return camelCase;
        }
        throw new IllegalArgumentException(
                "Invalid sort property: " + sortBy + ". Allowed: " + ALLOWED_SORT_PROPERTIES);
    }

    private static String toCamelCase(String snakeCase) {
        if (!snakeCase.contains("_")) {
            return snakeCase;
        }
        StringBuilder result = new StringBuilder();
        boolean upperNext = false;
        for (char ch : snakeCase.toCharArray()) {
            if (ch == '_') {
                upperNext = true;
            } else if (upperNext) {
                result.append(Character.toUpperCase(ch));
                upperNext = false;
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    private Sort sanitizeSort(Sort sort) {
        if (sort.isUnsorted()) {
            return Sort.by(Sort.Direction.ASC, "updatedAt");
        }
        for (Sort.Order order : sort) {
            if (!ALLOWED_SORT_PROPERTIES.contains(order.getProperty())) {
                throw new IllegalArgumentException(
                        "Invalid sort property: " + order.getProperty()
                                + ". Allowed: " + ALLOWED_SORT_PROPERTIES);
            }
        }
        return sort;
    }
}
