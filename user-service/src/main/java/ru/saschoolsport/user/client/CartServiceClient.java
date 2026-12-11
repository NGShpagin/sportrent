package ru.saschoolsport.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.saschoolsport.user.config.InternalApiKeyFeignConfig;
import ru.saschoolsport.user.dto.InternalCreateUserCartRequest;

@FeignClient(name = "cart-service", configuration = InternalApiKeyFeignConfig.class)
public interface CartServiceClient {

    @PostMapping("/v1/internal/cart")
    void createUserCart(@RequestBody InternalCreateUserCartRequest request);
}
