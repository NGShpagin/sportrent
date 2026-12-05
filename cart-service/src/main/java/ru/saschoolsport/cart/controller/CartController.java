package ru.saschoolsport.cart.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.saschoolsport.cart.dto.GetUserCartResponse;
import ru.saschoolsport.cart.service.CartService;

import java.util.UUID;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/cart")
    public ResponseEntity<GetUserCartResponse> getUserCart(@RequestHeader("X-User-Id")UUID userId) {
        return ResponseEntity.ok(cartService.getUserCart(userId));
    }
}
