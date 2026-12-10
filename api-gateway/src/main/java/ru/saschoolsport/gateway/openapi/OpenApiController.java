package ru.saschoolsport.gateway.openapi;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequiredArgsConstructor
public class OpenApiController {

    private static final JsonNode UNAVAILABLE = JsonMapper.builder().build()
            .createObjectNode()
            .put("message", "OpenAPI specification is unavailable");

    private final OpenApiAggregationService aggregationService;

    @GetMapping(value = "/v3/api-docs", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<JsonNode>> apiDocs() {
        return aggregationService.spec()
                .map(ResponseEntity::ok)
                .onErrorResume(OpenApiUnavailableException.class, ex -> Mono.just(
                        ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(UNAVAILABLE)
                ));
    }
}
