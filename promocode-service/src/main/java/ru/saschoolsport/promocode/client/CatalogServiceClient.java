package ru.saschoolsport.promocode.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.saschoolsport.promocode.config.InternalApiKeyFeignConfig;
import ru.saschoolsport.promocode.dto.GetModelsInfoInternalRequest;
import ru.saschoolsport.promocode.dto.GetModelsInfoInternalResponse;

@FeignClient(name = "catalog-service", configuration = InternalApiKeyFeignConfig.class)
public interface CatalogServiceClient {

    @PostMapping("/v1/internal/models/info")
    GetModelsInfoInternalResponse getModelsInfo(@RequestBody GetModelsInfoInternalRequest request);
}
