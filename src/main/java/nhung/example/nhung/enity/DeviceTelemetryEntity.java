package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "device_telemetry", indexes = {
        @Index(name = "idx_tel_gateway_time", columnList = "gateway_id, created_at"),
        @Index(name = "idx_tel_device_time", columnList = "device_id, created_at")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class DeviceTelemetryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gateway_id", nullable = false, length = 64)
    private String gatewayId;

    @Column(name = "device_id", nullable = false, length = 64)
    private String deviceId;

    @Column(name = "raw_line", nullable = false, length = 512)
    private String rawLine;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}

