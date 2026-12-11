package ru.saschoolsport.user.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.saschoolsport.user.dto.*;
import ru.saschoolsport.user.service.UserService;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class InternalUserController {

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

    @PostMapping("/v1/internal/users/{userId}/points/accrue")
    public ResponseEntity<AccruePointsResponse> accruePoints(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody AccruePointsRequest request) {
        return ResponseEntity.ok(userService.accruePoints(userId, request));
    }

    @GetMapping("/v1/internal/users/contact-info")
    public ResponseEntity<List<UserContactInfoDto>> getInternalUserContactInfo(
            @RequestParam(value = "userIds", required = true) List<UUID> userIds) {

        if (userIds.isEmpty()) {
            throw new IllegalArgumentException("Exactly one userId must be provided");
        }

        return ResponseEntity.ok(userService.getUserContactInfo(userIds));
    }

    @GetMapping("/v1/internal/users/{id}/check")
    public ResponseEntity<Boolean> checkUserExist(@PathVariable("id") UUID userId) {
        return ResponseEntity.ok(userService.checkUserExist(userId));
    }
}
