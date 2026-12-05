package ru.saschoolsport.order.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/**
 * Kept out of the {@code @SpringBootApplication} class so that test slices
 * do not try to build Feign clients.
 */
@Configuration
@EnableFeignClients(basePackages = "ru.saschoolsport.order.client")
public class FeignClientsConfig {
}

