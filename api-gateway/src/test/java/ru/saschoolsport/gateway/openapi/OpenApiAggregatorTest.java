package ru.saschoolsport.gateway.openapi;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiAggregatorTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final OpenApiAggregator aggregator = new OpenApiAggregator(jsonMapper);

    @Test
    void prefixesRoutedPathsAndDropsEverythingElse() {
        ObjectNode order = document("""
                {
                  "openapi": "3.1.0",
                  "paths": {
                    "/v1/orders": { "get": { "operationId": "getOrders" } },
                    "/v1/orders/{orderId}": { "get": { "operationId": "getOrderById" } },
                    "/v1/internal/cart": { "get": { "operationId": "internal" } }
                  }
                }
                """);
        ObjectNode promocode = document("""
                {
                  "openapi": "3.1.0",
                  "paths": {
                    "/v1/promocodes": { "get": { "operationId": "list" } },
                    "/v1/promocodes/{id}": { "get": { "operationId": "one" } },
                    "/v1/promocodes/{id}/extra": { "get": { "operationId": "nested" } }
                  }
                }
                """);

        ObjectNode merged = aggregator.merge("SportRent", List.of(
                new OpenApiAggregator.ServiceSpec("order-service", List.of("/v1/orders", "/v1/orders/**"), order),
                new OpenApiAggregator.ServiceSpec("promocode-service", List.of("/v1/promocodes", "/v1/promocodes/*"), promocode)
        ), Set.of());

        assertThat(merged.get("paths").propertyNames()).containsExactlyInAnyOrder(
                "/api/v1/orders",
                "/api/v1/orders/{orderId}",
                "/api/v1/promocodes",
                "/api/v1/promocodes/{id}"
        );
        assertThat(merged.path("servers").get(0).path("url").asString()).isEqualTo("/");
        assertThat(merged.path("paths").path("/api/v1/orders").path("get").path("security").get(0).has("bearerAuth")).isTrue();
    }

    @Test
    void publicOperationsDoNotRequireBearerAndGatewayHeadersAreRemoved() {
        ObjectNode auth = document("""
                {
                  "openapi": "3.1.0",
                  "paths": {
                    "/v1/auth/login": {
                      "post": {
                        "operationId": "login",
                        "parameters": [
                          { "name": "X-User-Id", "in": "header", "required": true },
                          { "name": "X-Internal-Api-Key", "in": "header", "required": true },
                          { "name": "page", "in": "query" }
                        ]
                      }
                    }
                  }
                }
                """);

        ObjectNode merged = aggregator.merge("SportRent", List.of(
                new OpenApiAggregator.ServiceSpec("auth-service", List.of("/v1/auth/**"), auth)
        ), Set.of("/api/v1/auth/login"));

        JsonNode login = merged.path("paths").path("/api/v1/auth/login").path("post");
        assertThat(login.has("security")).isFalse();
        assertThat(login.path("parameters")).hasSize(1);
        assertThat(login.path("parameters").get(0).path("name").asString()).isEqualTo("page");
    }

    @Test
    void renamesConflictingSchemasAndRewritesReferences() {
        ObjectNode order = document("""
                {
                  "openapi": "3.1.0",
                  "paths": {
                    "/v1/orders": {
                      "post": {
                        "operationId": "createOrder",
                        "requestBody": { "content": { "application/json": { "schema": { "$ref": "#/components/schemas/ErrorResponse" } } } }
                      }
                    }
                  },
                  "components": {
                    "schemas": {
                      "ErrorResponse": { "type": "object", "properties": { "message": { "type": "string" } } }
                    }
                  }
                }
                """);
        ObjectNode user = document("""
                {
                  "openapi": "3.1.0",
                  "paths": {
                    "/v1/users/register": {
                      "post": {
                        "operationId": "createOrder",
                        "requestBody": { "content": { "application/json": { "schema": { "$ref": "#/components/schemas/ErrorResponse" } } } }
                      }
                    }
                  },
                  "components": {
                    "schemas": {
                      "ErrorResponse": { "type": "object", "properties": { "code": { "type": "string" } } },
                      "Wrapper": { "$ref": "#/components/schemas/ErrorResponse" }
                    }
                  }
                }
                """);

        ObjectNode merged = aggregator.merge("SportRent", List.of(
                new OpenApiAggregator.ServiceSpec("order-service", List.of("/v1/orders"), order),
                new OpenApiAggregator.ServiceSpec("user-service", List.of("/v1/users/**"), user)
        ), Set.of("/api/v1/users/register"));

        JsonNode schemas = merged.path("components").path("schemas");
        assertThat(schemas.path("ErrorResponse").path("properties").has("message")).isTrue();
        assertThat(schemas.path("UserErrorResponse").path("properties").has("code")).isTrue();
        assertThat(schemas.path("Wrapper").path("$ref").asString()).isEqualTo("#/components/schemas/UserErrorResponse");
        assertThat(merged.path("paths").path("/api/v1/orders").path("post").path("requestBody")
                .path("content").path("application/json").path("schema").path("$ref").asString())
                .isEqualTo("#/components/schemas/ErrorResponse");
        assertThat(merged.path("paths").path("/api/v1/users/register").path("post").path("requestBody")
                .path("content").path("application/json").path("schema").path("$ref").asString())
                .isEqualTo("#/components/schemas/UserErrorResponse");
        assertThat(merged.path("paths").path("/api/v1/users/register").path("post").path("operationId").asString())
                .isEqualTo("UserCreateOrder");
        assertThat(merged.path("paths").path("/api/v1/users/register").path("post").has("security")).isFalse();
    }

    @Test
    void identicalSchemasStayShared() {
        String schema = """
                { "type": "object", "properties": { "message": { "type": "string" } } }
                """;
        ObjectNode order = document("""
                {
                  "openapi": "3.1.0",
                  "paths": { "/v1/orders": { "get": { "operationId": "orders" } } },
                  "components": { "schemas": { "ErrorResponse": %s } }
                }
                """.formatted(schema));
        ObjectNode cart = document("""
                {
                  "openapi": "3.1.0",
                  "paths": { "/v1/cart": { "get": { "operationId": "cart" } } },
                  "components": { "schemas": { "ErrorResponse": %s } }
                }
                """.formatted(schema));

        ObjectNode merged = aggregator.merge("SportRent", List.of(
                new OpenApiAggregator.ServiceSpec("order-service", List.of("/v1/orders"), order),
                new OpenApiAggregator.ServiceSpec("cart-service", List.of("/v1/cart"), cart)
        ), Set.of());

        assertThat(merged.path("components").path("schemas").propertyNames()).containsExactly("ErrorResponse");
    }

    private ObjectNode document(String json) {
        return (ObjectNode) jsonMapper.readTree(json);
    }
}
