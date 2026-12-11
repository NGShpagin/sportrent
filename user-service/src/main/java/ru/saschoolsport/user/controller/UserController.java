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

    @PostMapping("/v1/internal/auth/validate")
    public ResponseEntity<UserDto> validateCredentials(@Valid @RequestBody ValidateRequest request) {
        log.info("Validating credentials for user: {}", request.getEmail());
        try {
            UserDto dto = UserDto.fromEntity(userService.validateCredentials(request.getEmail(), request.getPassword()));
            return ResponseEntity.ok(dto);
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            // Always return 401 — never reveal whether user or password was wrong
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/v1/internal/users")
    public ResponseEntity<UserDto> getInternalUser(
            @RequestParam(value = "userId", required = false) UUID userId,
            @RequestParam(value = "email", required = false) String email) {

        if ((userId == null && email == null) || (userId != null && email != null)) {
            throw new IllegalArgumentException("Exactly one of userId or email must be provided");
        }

        return ResponseEntity.ok(userService.getInternalUser(userId, email));
    }

    @PostMapping("/v1/internal/users/{userId}/points/spend")
    public ResponseEntity<SpendPointsResponse> spendPoints(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody SpendPointsRequest request) {
        return ResponseEntity.ok(userService.spendPoints(userId, request));
    }

    @PostMapping("/v1/internal/users/{userId}/points/restore")
    public ResponseEntity<Void> restorePoints(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody RestorePointsRequest request) {
        userService.restorePoints(userId, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/v1/internal/users/contact-info")
    public ResponseEntity<List<UserContactInfoDto>> getInternalUserContactInfo(
            @RequestParam(value = "userIds", required = true) List<UUID> userIds) {

        if (userIds.isEmpty()) {
            throw new IllegalArgumentException("Exactly one userId must be provided");
        }

        return ResponseEntity.ok(userService.getUserContactInfo(userIds));
    }

    @GetMapping("/v1/users/{id}/check")
    public ResponseEntity<Boolean> checkUserExist(@PathVariable("id") UUID userId) {
        return ResponseEntity.ok(userService.checkUserExist(userId));
    }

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
