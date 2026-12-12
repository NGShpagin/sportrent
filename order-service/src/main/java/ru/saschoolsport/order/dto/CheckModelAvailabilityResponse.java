package ru.saschoolsport.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CheckModelAvailabilityResponse {
    private List<AvailableModel> available;
    private List<UnavailableModel> unavailable;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailableModel {
        private UUID modelId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UnavailableModel {
        private UUID modelId;
        private String message;
    }
}
