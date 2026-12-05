package ru.saschoolsport.cart.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "ru.saschoolsport.cart.client")
public class FeignClientsConfig {
}
