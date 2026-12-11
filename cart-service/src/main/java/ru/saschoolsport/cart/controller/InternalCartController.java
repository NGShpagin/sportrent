package ru.saschoolsport.cart.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.saschoolsport.cart.dto.InternalCreateUserCartRequest;
import ru.saschoolsport.cart.dto.InternalGetUserCartResponse;
import ru.saschoolsport.cart.service.CartService;

import java.util.UUID;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class InternalCartController {

    private final CartService cartService;

    @GetMapping("/v1/internal/cart")
    public ResponseEntity<InternalGetUserCartResponse> internalGetUserCart(@RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(cartService.internalGetUserCart(userId));
    }

    @PostMapping("/v1/internal/cart")
    public ResponseEntity<Void> internalCreateUserCart(@Valid @RequestBody InternalCreateUserCartRequest request) {
        cartService.createCart(request.getUserId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/v1/internal/cart")
    public ResponseEntity<Void> clearUserCart(@RequestHeader("X-User-Id") UUID userId) {
        cartService.clearUserCart(userId);
        return ResponseEntity.noContent().build();
    }
}
