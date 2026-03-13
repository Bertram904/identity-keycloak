package com.embedded.smartlocker.modules.locker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record LockerRequest(
        @NotNull(message = "Station ID is required")
        UUID stationId,

        @NotBlank(message = "Box number is required")
        String boxNumber,

        @NotNull(message = "Hardware PIN (GPIO) is required")
        Integer hardwarePin
) {}