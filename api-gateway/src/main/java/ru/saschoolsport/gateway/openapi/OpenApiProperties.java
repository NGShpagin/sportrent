package ru.saschoolsport.gateway.openapi;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "gateway.openapi")
public class OpenApiProperties {

    private Duration cacheTtl = Duration.ofSeconds(30);
    private Duration fetchTimeout = Duration.ofSeconds(5);
    private String title = "SportRent";
    private List<Service> services = new ArrayList<>();

    @Getter
    @Setter
    public static class Service {
        /** Eureka service id, also the host the load-balanced client calls. */
        private String name;
        /** Path patterns on the service (no /api prefix) that the gateway actually routes. */
        private List<String> paths = new ArrayList<>();
    }
}
