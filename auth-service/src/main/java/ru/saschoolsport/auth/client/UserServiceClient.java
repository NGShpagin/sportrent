package ru.saschoolsport.auth.client;

import ru.saschoolsport.auth.client.fallback.UserServiceClientFallback;
import ru.saschoolsport.auth.dto.LoginRequest;
import ru.saschoolsport.auth.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "user-service", fallbackFactory = UserServiceClientFallback.class)
public interface UserServiceClient {

    @PostMapping("/v1/internal/auth/validate")
    UserDto authenticate(@RequestBody LoginRequest validateRequest);

    @GetMapping("/v1/internal/users")
    UserDto getUser(@RequestParam(value = "userId", required = false) UUID userId,
                        @RequestParam(value = "email", required = false) String email);
}
