package ru.saschoolsport.user.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/**
 * Kept out of the application class so test slices do not build Feign clients.
 */
@Configuration
@EnableFeignClients(basePackages = "ru.saschoolsport.user.client")
public class FeignClientsConfig {
}
