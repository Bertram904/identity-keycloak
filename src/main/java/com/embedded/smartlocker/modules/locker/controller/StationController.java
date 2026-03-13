package com.embedded.smartlocker.modules.locker.controller;

import com.embedded.smartlocker.core.common.ApiResponse;
import com.embedded.smartlocker.modules.locker.dto.request.StationRequest;
import com.embedded.smartlocker.modules.locker.dto.response.StationResponse;
import com.embedded.smartlocker.modules.locker.service.StationService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stations")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StationController {

    StationService stationService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<StationResponse> createStation(@Valid @RequestBody StationRequest request) {
        return ApiResponse.success(stationService.createStation(request));
    }

    @GetMapping
    public ApiResponse<List<StationResponse>> getAllStations() {
        return ApiResponse.success(stationService.getAllStations());
    }

    @GetMapping("/{id}")
    public ApiResponse<StationResponse> getStationById(@PathVariable UUID id) {
        return ApiResponse.success(stationService.getStationById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<StationResponse> updateStation(@PathVariable UUID id, @Valid @RequestBody StationRequest request) {
        return ApiResponse.success(stationService.updateStation(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<String> deleteStation(@PathVariable UUID id) {
        stationService.deleteStation(id);
        return ApiResponse.success("Station deleted successfully");
    }
}