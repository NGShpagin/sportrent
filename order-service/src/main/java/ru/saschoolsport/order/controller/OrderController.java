package ru.saschoolsport.order.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.saschoolsport.order.dto.GetOrderResponse;
import ru.saschoolsport.order.service.OrderService;

@Slf4j
@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<GetOrderResponse> getOrders(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort_by", defaultValue = "updatedAt") String sortBy,
            @RequestParam(value = "sort_dir", defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(GetOrderResponse.from(orderService.getOrders(page, size, sortBy, sortDir)));
    }
}
