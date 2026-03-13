package com.embedded.smartlocker.modules.locker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StationRequest(
        @NotBlank(message = "Station code is required")
        String code,

        @NotBlank(message = "MAC address is required")
        @Pattern(regexp = "^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$", message = "Invalid MAC Address format")
        String macAddress
) {}