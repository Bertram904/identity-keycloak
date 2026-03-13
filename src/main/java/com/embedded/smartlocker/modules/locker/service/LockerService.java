package com.embedded.smartlocker.modules.locker.service;

import com.embedded.smartlocker.modules.locker.dto.request.LockerRequest;
import com.embedded.smartlocker.modules.locker.dto.response.LockerResponse;

import java.util.List;
import java.util.UUID;

public interface LockerService {
    LockerResponse createLocker(LockerRequest request);
    LockerResponse updateLocker(UUID id, LockerRequest request);
    LockerResponse getLockerById(UUID id);
    List<LockerResponse> getAllLockers();
    List<LockerResponse> getLockersByStationId(UUID stationId);
    void deleteLocker(UUID id);
}