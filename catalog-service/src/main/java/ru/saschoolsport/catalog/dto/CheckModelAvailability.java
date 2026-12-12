package ru.saschoolsport.catalog.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

public class CheckModelAvailability {

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotEmpty(message = "modelIds is required")
        private List<@NotNull(message = "modelId is required") UUID> modelIds;

        @NotNull(message = "pickupPointId is required")
        private UUID pickupPointId;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private List<AvailableModel> available;
        private List<UnavailableModel> unavailable;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailableModel {
        private UUID modelId;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UnavailableModel {
        private UUID modelId;
        private String message;
    }
}
