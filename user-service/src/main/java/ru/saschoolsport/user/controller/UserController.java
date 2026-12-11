package ru.saschoolsport.user.controller;

import ru.saschoolsport.user.dto.*;
import ru.saschoolsport.user.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/v1/users/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable("id") UUID userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @GetMapping("/v1/users")
    public ResponseEntity<PagedUserResponse> getUsersList(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort_by", defaultValue = "updatedAt") String sortBy,
            @RequestParam(value = "sort_dir", defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(PagedUserResponse.from(userService.getUsers(page, size, sortBy, sortDir)));
    }

    @PutMapping("/v1/users/{id}")
    public ResponseEntity<Void> updateUser(
            @PathVariable("id") UUID userId,
            @Valid @RequestBody UpdateUserRequest request) {
        userService.updateUser(userId, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/v1/users/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registering new user: {}", request.getEmail());
        RegisterResponse body = RegisterResponse.fromEntity(userService.createUser(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/v1/me/profile")
    public ResponseEntity<UserProfileDto> profile(
            @RequestHeader(value = "X-User-Id") String requestUserId) {

        if (requestUserId == null || requestUserId.isBlank()) {
            throw new IllegalArgumentException("Missing or empty X-User-Id header");
        }

        try {
            UUID userId = UUID.fromString(requestUserId);
            return ResponseEntity.ok(userService.getUserProfile(userId));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid X-User-Id format: " + requestUserId);
        }
    }

    @DeleteMapping("/v1/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") UUID userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
