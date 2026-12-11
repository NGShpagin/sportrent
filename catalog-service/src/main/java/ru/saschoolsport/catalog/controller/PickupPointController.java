package ru.saschoolsport.catalog.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.saschoolsport.catalog.dto.GetPickupPointResponse;
import ru.saschoolsport.catalog.service.PickupPointService;

import java.util.UUID;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class PickupPointController {

    private final PickupPointService pickupPointService;

    @GetMapping("/v1/internal/pickup-points/{id}")
    public ResponseEntity<GetPickupPointResponse> getPickupPoint(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(pickupPointService.getActive(id));
    }
}
