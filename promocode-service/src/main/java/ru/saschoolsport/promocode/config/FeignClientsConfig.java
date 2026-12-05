package ru.saschoolsport.promocode.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "ru.saschoolsport.promocode.client")
public class FeignClientsConfig {
}
