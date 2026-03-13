package com.embedded.smartlocker.modules.locker.dto.response;

import java.util.UUID;

public record StationResponse(
        UUID id,
        String code,
        String macAddress,
        String status
) {}