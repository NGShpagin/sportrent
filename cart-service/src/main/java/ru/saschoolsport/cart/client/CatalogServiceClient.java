package ru.saschoolsport.cart.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.saschoolsport.cart.config.InternalApiKeyFeignConfig;
import ru.saschoolsport.cart.dto.GetModelsInfoInternalRequest;
import ru.saschoolsport.cart.dto.GetModelsInfoInternalResponse;

@FeignClient(name = "catalog-service", configuration = InternalApiKeyFeignConfig.class)
public interface CatalogServiceClient {

    @PostMapping("/v1/internal/models/info")
    GetModelsInfoInternalResponse getModelsInfo(@RequestBody GetModelsInfoInternalRequest request);
}
