package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "device_commands", indexes = {
        @Index(name = "idx_cmd_gateway_status_time", columnList = "gateway_id, status, created_at"),
        @Index(name = "idx_cmd_device_time", columnList = "device_id, created_at")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class DeviceCommandEntity {

    public enum Status { PENDING, SENT, DONE, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gateway_id", nullable = false, length = 64)
    private String gatewayId;

    @Column(name = "device_id", nullable = false, length = 64)
    private String deviceId;

    @Column(nullable = false, length = 64)
    private String cmd; // PUMP_ON, LIGHT1_OFF...

    @Column(nullable = false, length = 255)
    private String payload; // chuỗi gửi Arduino, thường = cmd

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status = Status.PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "done_at")
    private Instant doneAt;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;
}
