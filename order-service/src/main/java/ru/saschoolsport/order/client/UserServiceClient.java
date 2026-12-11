package ru.saschoolsport.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.saschoolsport.order.config.InternalApiKeyFeignConfig;
import ru.saschoolsport.order.dto.AccruePointsRequest;
import ru.saschoolsport.order.dto.AccruePointsResponse;
import ru.saschoolsport.order.dto.RestorePointsRequest;
import ru.saschoolsport.order.dto.SpendPointsRequest;
import ru.saschoolsport.order.dto.SpendPointsResponse;

import java.util.UUID;

@FeignClient(name = "user-service", configuration = InternalApiKeyFeignConfig.class)
public interface UserServiceClient {

    @PostMapping("/v1/internal/users/{userId}/points/spend")
    SpendPointsResponse spendPoints(@PathVariable("userId") UUID userId, @RequestBody SpendPointsRequest request);

    @PostMapping("/v1/internal/users/{userId}/points/restore")
    void restorePoints(@PathVariable("userId") UUID userId, @RequestBody RestorePointsRequest request);

    @PostMapping("/v1/internal/users/{userId}/points/accrue")
    AccruePointsResponse accruePoints(@PathVariable("userId") UUID userId, @RequestBody AccruePointsRequest request);
}
