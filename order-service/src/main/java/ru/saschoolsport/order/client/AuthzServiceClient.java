package ru.saschoolsport.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import ru.saschoolsport.order.config.InternalApiKeyFeignConfig;
import ru.saschoolsport.order.dto.PermissionCheckResponse;

import java.util.UUID;

@FeignClient(name = "authz-service", configuration = InternalApiKeyFeignConfig.class)
public interface AuthzServiceClient {

    @GetMapping("/v1/internal/permissions/check")
    PermissionCheckResponse hasPermission(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestParam("permission") String permission);
}
