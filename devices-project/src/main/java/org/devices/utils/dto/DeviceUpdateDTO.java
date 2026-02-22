package org.devices.utils.dto;

import lombok.Data;
import org.devices.entity.enums.DeviceState;

@Data
public class DeviceUpdateDTO {
    private String name;
    private String brand;
    private DeviceState state;
}