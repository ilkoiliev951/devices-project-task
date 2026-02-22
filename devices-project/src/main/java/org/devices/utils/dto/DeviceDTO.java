package org.devices.utils.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.devices.entity.enums.DeviceState;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class DeviceDTO {
    private UUID id;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotNull(message = "State is required")
    private DeviceState state;

    private LocalDateTime creationTime;
}