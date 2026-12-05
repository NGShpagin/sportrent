package ru.saschoolsport.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.saschoolsport.order.config.InternalApiKeyFeignConfig;
import ru.saschoolsport.order.dto.GetModelsInfoInternalRequest;
import ru.saschoolsport.order.dto.GetModelsInfoInternalResponse;

@FeignClient(name = "catalog-service", configuration = InternalApiKeyFeignConfig.class)
public interface CatalogServiceClient {

    @PostMapping("/v1/internal/models/info")
    GetModelsInfoInternalResponse getModelsInfo(@RequestBody GetModelsInfoInternalRequest request);
}
