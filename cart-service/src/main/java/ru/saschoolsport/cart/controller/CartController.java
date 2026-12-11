package ru.saschoolsport.cart.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.saschoolsport.cart.dto.*;
import ru.saschoolsport.cart.service.CartService;

import java.util.UUID;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/v1/cart")
    public ResponseEntity<GetUserCartResponse> getUserCart(@RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(cartService.getUserCart(userId));
    }

    @PutMapping("/v1/cart")
    public ResponseEntity<UpdateUserCartResponse> updateUserCart(@RequestHeader("X-User-Id") UUID userId,
                                                                 @Valid @RequestBody UpdateUserCartRequest request) {
        return ResponseEntity.ok(cartService.updateCart(userId, request));
    }

    @PatchMapping("/v1/cart-items/{id}")
    public ResponseEntity<Void> updateUserCartItemQuantity(@RequestHeader("X-User-Id") UUID userId,
                                                           @PathVariable(name = "id") UUID cartItemId,
                                                           @Valid @RequestBody UpdateUserCartItemQuantityRequest request) {
        cartService.updateCartItemQuantity(userId, cartItemId, request.getTotalQuantity());
        return ResponseEntity.ok().build();
    }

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

    @PostMapping("/v1/cart-items")
    public ResponseEntity<Void> addModelToCart(@RequestHeader("X-User-Id") UUID userId,
                                               @Valid @RequestBody AddItemToCartRequest request) {
        cartService.addModelToCart(userId, request.getModelId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/v1/cart-items/{id}")
    public ResponseEntity<Void> deleteItemToCart(@RequestHeader("X-User-Id") UUID userId,
                                                 @PathVariable("id") UUID id) {
        cartService.deleteCartItem(userId, id);
        return ResponseEntity.ok().build();
    }
}
