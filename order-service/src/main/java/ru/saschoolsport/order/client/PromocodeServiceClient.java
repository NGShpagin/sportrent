package ru.saschoolsport.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.saschoolsport.order.config.InternalApiKeyFeignConfig;
import ru.saschoolsport.order.dto.ReleasePromocodeRequest;
import ru.saschoolsport.order.dto.UsePromocodeRequest;
import ru.saschoolsport.order.dto.UsePromocodeResponse;

@FeignClient(name = "promocode-service", configuration = InternalApiKeyFeignConfig.class)
public interface PromocodeServiceClient {

    @PostMapping("/v1/internal/promocodes/use")
    UsePromocodeResponse usePromocode(@RequestBody UsePromocodeRequest request);

    @PostMapping("/v1/internal/promocodes/release")
    void releasePromocode(@RequestBody ReleasePromocodeRequest request);
}
