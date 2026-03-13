package com.embedded.smartlocker.modules.locker.service;

import com.embedded.smartlocker.modules.locker.dto.request.StationRequest;
import com.embedded.smartlocker.modules.locker.dto.response.StationResponse;

import java.util.List;
import java.util.UUID;

public interface StationService {
    StationResponse createStation(StationRequest request);
    StationResponse updateStation(UUID id, StationRequest request);
    StationResponse getStationById(UUID id);
    List<StationResponse> getAllStations();
    void deleteStation(UUID id);
}