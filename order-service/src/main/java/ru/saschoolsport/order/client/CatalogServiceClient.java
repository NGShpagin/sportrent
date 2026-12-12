package ru.saschoolsport.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.saschoolsport.order.config.InternalApiKeyFeignConfig;
import ru.saschoolsport.order.dto.CheckModelAvailabilityRequest;
import ru.saschoolsport.order.dto.CheckModelAvailabilityResponse;
import ru.saschoolsport.order.dto.GetModelsInfoInternalRequest;
import ru.saschoolsport.order.dto.GetModelsInfoInternalResponse;
import ru.saschoolsport.order.dto.GetPickupPointResponse;

import java.util.UUID;

@FeignClient(name = "catalog-service", configuration = InternalApiKeyFeignConfig.class)
public interface CatalogServiceClient {

    @PostMapping("/v1/internal/models/info")
    GetModelsInfoInternalResponse getModelsInfo(@RequestBody GetModelsInfoInternalRequest request);

    @GetMapping("/v1/internal/pickup-points/{id}")
    GetPickupPointResponse getPickupPointById(@PathVariable("id") UUID id);

    @PostMapping("/v1/models/check-availability")
    CheckModelAvailabilityResponse checkModelAvailability(@RequestBody CheckModelAvailabilityRequest request);
}
