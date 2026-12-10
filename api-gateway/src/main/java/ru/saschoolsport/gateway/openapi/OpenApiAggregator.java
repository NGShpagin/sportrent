package ru.saschoolsport.gateway.openapi;

import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Component;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Merges per-service OpenAPI documents into the single specification clients call through the gateway.
 * Paths gain the /api prefix that StripPrefix removes, and schemas that differ across services are renamed.
 */
@Component
public class OpenApiAggregator {

    static final List<String> COMPONENT_SECTIONS = List.of(
            "schemas", "parameters", "requestBodies", "responses", "headers", "examples", "links", "callbacks"
    );

    private static final List<String> HTTP_METHODS = List.of(
            "get", "post", "put", "delete", "patch", "head", "options", "trace"
    );

    private static final Set<String> HIDDEN_HEADERS = Set.of(
            "x-user-id", "x-email", "x-internal-api-key"
    );

    private final JsonMapper jsonMapper;

    public OpenApiAggregator(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public ObjectNode merge(String title, List<ServiceSpec> services, Set<String> publicPaths) {
        ObjectNode root = jsonMapper.createObjectNode();
        root.put("openapi", openApiVersion(services));
        root.set("info", info(title));
        root.set("servers", servers());

        ObjectNode paths = jsonMapper.createObjectNode();
        ObjectNode components = jsonMapper.createObjectNode();
        components.set("securitySchemes", securitySchemes());
        ArrayNode bearerSecurity = bearerSecurity();
        Set<String> operationIds = new HashSet<>();
        PathPatternParser parser = new PathPatternParser();

        for (ServiceSpec service : services) {
            if (service.document() == null || !service.document().isObject()) {
                continue;
            }
            Map<String, Map<String, String>> renames = mergeComponents(
                    components, objectOrNull(service.document().get("components")), schemaPrefix(service.name())
            );
            JsonNode servicePaths = service.document().get("paths");
            if (servicePaths == null || !servicePaths.isObject()) {
                continue;
            }
            List<PathPattern> patterns = service.pathPatterns().stream().map(parser::parse).toList();
            for (String servicePath : namesOf(servicePaths)) {
                if (!matches(servicePath, patterns)) {
                    continue;
                }
                String gatewayPath = "/api" + (servicePath.startsWith("/") ? servicePath : "/" + servicePath);
                ObjectNode pathItem = (ObjectNode) rewriteRefs(servicePaths.get(servicePath), renames);
                publishPath(paths, pathItem, gatewayPath, publicPaths, bearerSecurity, operationIds, service.name());
            }
        }

        dropEmptySections(components);
        root.set("paths", paths);
        root.set("components", components);
        return root;
    }

    private void publishPath(
            ObjectNode paths,
            ObjectNode pathItem,
            String gatewayPath,
            Set<String> publicPaths,
            ArrayNode bearerSecurity,
            Set<String> operationIds,
            String serviceName
    ) {
        stripParameters(pathItem);
        for (String method : HTTP_METHODS) {
            JsonNode operationNode = pathItem.get(method);
            if (!(operationNode instanceof ObjectNode operation)) {
                continue;
            }
            stripParameters(operation);
            if (publicPaths.contains(gatewayPath)) {
                operation.remove("security");
            } else {
                operation.set("security", bearerSecurity.deepCopy());
            }
            deduplicateOperationId(operation, serviceName, operationIds);
        }

        JsonNode existing = paths.get(gatewayPath);
        if (!(existing instanceof ObjectNode existingItem)) {
            paths.set(gatewayPath, pathItem);
            return;
        }
        for (String method : HTTP_METHODS) {
            if (pathItem.get(method) != null && existingItem.get(method) == null) {
                existingItem.set(method, pathItem.get(method));
            }
        }
    }

    private Map<String, Map<String, String>> mergeComponents(ObjectNode mergedComponents, ObjectNode incoming, String prefix) {
        Map<String, Map<String, String>> renames = new LinkedHashMap<>();
        if (incoming == null) {
            return renames;
        }
        for (String section : COMPONENT_SECTIONS) {
            ObjectNode incomingSection = objectOrNull(incoming.get(section));
            if (incomingSection == null || incomingSection.isEmpty()) {
                continue;
            }
            ObjectNode mergedSection = section(mergedComponents, section);
            Map<String, String> resolved = resolveRenames(incomingSection, mergedSection, renames, section, prefix);
            renames.put(section, resolved);
            ObjectNode rewritten = rewriteSection(incomingSection, resolved, renames);
            for (String name : namesOf(incomingSection)) {
                mergedSection.set(resolved.get(name), rewritten.get(resolved.get(name)));
            }
        }
        return renames;
    }

    private Map<String, String> resolveRenames(
            ObjectNode incoming,
            ObjectNode merged,
            Map<String, Map<String, String>> allRenames,
            String section,
            String prefix
    ) {
        List<String> names = namesOf(incoming);
        Map<String, String> renames = identity(names);
        allRenames.put(section, renames);
        ObjectNode rewritten = rewriteSection(incoming, renames, allRenames);
        for (int attempt = 0; attempt <= names.size(); attempt++) {
            Map<String, String> next = new LinkedHashMap<>();
            Set<String> claimed = new HashSet<>();
            boolean changed = false;
            for (String name : names) {
                String target = renames.get(name);
                JsonNode body = rewritten.get(target);
                JsonNode existing = merged.get(target);
                boolean collision = claimed.contains(target) || (existing != null && !existing.equals(body));
                if (collision) {
                    target = uniqueName(prefix + capitalize(name), merged, claimed);
                    changed = true;
                }
                claimed.add(target);
                next.put(name, target);
            }
            renames = next;
            allRenames.put(section, renames);
            if (!changed) {
                return renames;
            }
            rewritten = rewriteSection(incoming, renames, allRenames);
        }
        return renames;
    }

    private ObjectNode rewriteSection(
            ObjectNode incoming,
            Map<String, String> renames,
            Map<String, Map<String, String>> allRenames
    ) {
        ObjectNode rewritten = jsonMapper.createObjectNode();
        for (String name : namesOf(incoming)) {
            rewritten.set(renames.get(name), rewriteRefs(incoming.get(name), allRenames));
        }
        return rewritten;
    }

    private JsonNode rewriteRefs(JsonNode node, Map<String, Map<String, String>> renames) {
        if (node.isObject()) {
            ObjectNode out = jsonMapper.createObjectNode();
            for (String field : namesOf(node)) {
                JsonNode child = node.get(field);
                if ("$ref".equals(field) && child.isString()) {
                    out.put(field, renameRef(child.asString(), renames));
                } else {
                    out.set(field, rewriteRefs(child, renames));
                }
            }
            return out;
        }
        if (node.isArray()) {
            ArrayNode out = jsonMapper.createArrayNode();
            for (JsonNode child : node) {
                out.add(rewriteRefs(child, renames));
            }
            return out;
        }
        return node;
    }

    private static String renameRef(String ref, Map<String, Map<String, String>> renames) {
        String marker = "#/components/";
        if (!ref.startsWith(marker)) {
            return ref;
        }
        String rest = ref.substring(marker.length());
        int slash = rest.indexOf('/');
        if (slash < 0) {
            return ref;
        }
        String section = rest.substring(0, slash);
        String name = rest.substring(slash + 1);
        Map<String, String> sectionRenames = renames.get(section);
        if (sectionRenames == null) {
            return ref;
        }
        String renamed = sectionRenames.get(name);
        if (renamed == null || renamed.equals(name)) {
            return ref;
        }
        return marker + section + "/" + renamed;
    }

    private void stripParameters(ObjectNode container) {
        JsonNode parameters = container.get("parameters");
        if (parameters == null || !parameters.isArray()) {
            return;
        }
        ArrayNode kept = jsonMapper.createArrayNode();
        for (JsonNode parameter : parameters) {
            if (!isHiddenHeader(parameter)) {
                kept.add(parameter);
            }
        }
        if (kept.isEmpty()) {
            container.remove("parameters");
        } else {
            container.set("parameters", kept);
        }
    }

    private static boolean isHiddenHeader(JsonNode parameter) {
        if (!parameter.isObject()) {
            return false;
        }
        String location = parameter.path("in").asString("");
        String name = parameter.path("name").asString("");
        return "header".equalsIgnoreCase(location) && HIDDEN_HEADERS.contains(name.toLowerCase(Locale.ROOT));
    }

    private static void deduplicateOperationId(ObjectNode operation, String serviceName, Set<String> operationIds) {
        JsonNode id = operation.get("operationId");
        if (id == null || !id.isString()) {
            return;
        }
        String value = id.asString();
        if (operationIds.add(value)) {
            return;
        }
        String candidate = schemaPrefix(serviceName) + capitalize(value);
        int suffix = 2;
        while (!operationIds.add(candidate)) {
            candidate = schemaPrefix(serviceName) + capitalize(value) + suffix++;
        }
        operation.put("operationId", candidate);
    }

    private static boolean matches(String path, List<PathPattern> patterns) {
        PathContainer container = PathContainer.parsePath(path);
        for (PathPattern pattern : patterns) {
            if (pattern.matches(container)) {
                return true;
            }
        }
        return false;
    }

    private void dropEmptySections(ObjectNode components) {
        List<String> empty = new ArrayList<>();
        for (String name : namesOf(components)) {
            JsonNode section = components.get(name);
            if (section.isObject() && section.isEmpty() && !"securitySchemes".equals(name)) {
                empty.add(name);
            }
        }
        if (!empty.isEmpty()) {
            components.remove(empty);
        }
    }

    private ObjectNode info(String title) {
        ObjectNode info = jsonMapper.createObjectNode();
        info.put("title", title);
        info.put("version", "v1");
        info.put("description",
                "API exposed by the gateway. Send Authorization: Bearer <token> from POST /api/v1/auth/login.");
        return info;
    }

    private ArrayNode servers() {
        ArrayNode servers = jsonMapper.createArrayNode();
        servers.add(jsonMapper.createObjectNode().put("url", "/"));
        return servers;
    }

    private ObjectNode securitySchemes() {
        ObjectNode schemes = jsonMapper.createObjectNode();
        ObjectNode bearer = jsonMapper.createObjectNode();
        bearer.put("type", "http");
        bearer.put("scheme", "bearer");
        bearer.put("bearerFormat", "JWT");
        schemes.set("bearerAuth", bearer);
        return schemes;
    }

    private ArrayNode bearerSecurity() {
        ArrayNode security = jsonMapper.createArrayNode();
        ObjectNode requirement = jsonMapper.createObjectNode();
        requirement.set("bearerAuth", jsonMapper.createArrayNode());
        security.add(requirement);
        return security;
    }

    private ObjectNode section(ObjectNode components, String name) {
        JsonNode existing = components.get(name);
        if (existing instanceof ObjectNode object) {
            return object;
        }
        ObjectNode created = jsonMapper.createObjectNode();
        components.set(name, created);
        return created;
    }

    private static String openApiVersion(List<ServiceSpec> services) {
        for (ServiceSpec service : services) {
            if (service.document() == null) {
                continue;
            }
            JsonNode version = service.document().get("openapi");
            if (version != null && version.isString()) {
                return version.asString();
            }
        }
        return "3.1.0";
    }

    static String schemaPrefix(String serviceName) {
        String base = serviceName.endsWith("-service")
                ? serviceName.substring(0, serviceName.length() - "-service".length())
                : serviceName;
        return capitalize(base);
    }

    private static String capitalize(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private static String uniqueName(String base, ObjectNode merged, Set<String> claimed) {
        String candidate = base;
        int suffix = 2;
        while (merged.get(candidate) != null || claimed.contains(candidate)) {
            candidate = base + suffix++;
        }
        return candidate;
    }

    private static Map<String, String> identity(List<String> names) {
        Map<String, String> renames = new LinkedHashMap<>();
        for (String name : names) {
            renames.put(name, name);
        }
        return renames;
    }

    private static ObjectNode objectOrNull(JsonNode node) {
        return node instanceof ObjectNode object ? object : null;
    }

    private static List<String> namesOf(JsonNode node) {
        if (node == null || !node.isObject()) {
            return List.of();
        }
        return List.copyOf(node.propertyNames());
    }

    public record ServiceSpec(String name, List<String> pathPatterns, JsonNode document) {
    }
}
