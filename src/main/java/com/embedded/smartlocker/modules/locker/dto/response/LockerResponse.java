package com.embedded.smartlocker.modules.locker.dto.response;

import java.util.UUID;

public record LockerResponse(
        UUID id,
        UUID stationId,
        String stationCode,
        String boxNumber,
        Integer hardwarePin,
        String logicalStatus,
        String physicalDoorStatus,
        Long version
) {}