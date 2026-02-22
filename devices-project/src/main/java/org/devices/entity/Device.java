package org.devices.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.devices.entity.enums.DeviceState;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "devices", indexes = {
        @Index(name = "idx_brand", columnList = "brand"),
        @Index(name = "idx_state", columnList = "state")
})
@Data
public class Device {
    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceState state;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime creationTime;
}