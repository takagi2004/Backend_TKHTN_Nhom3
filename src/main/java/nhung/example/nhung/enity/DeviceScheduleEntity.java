package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "device_schedule")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class DeviceScheduleEntity {

    public enum Type { ONE_TIME, DAILY_TIME }
    public enum Status { ACTIVE, PAUSED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String gatewayId;
    private String deviceId;

    // LIGHT1_ON / FAN_OFF / PUMP_ON / "1:HELLO" ...
    private String cmd;

    // nếu null => tự set = cmd
    private String payload;

    @Enumerated(EnumType.STRING)
    private Type type;

    @Enumerated(EnumType.STRING)
    private Status status;

    // ONE_TIME
    private Instant runAt;

    // DAILY_TIME: 0..1439
    private Integer minuteOfDay;

    // lần chạy tiếp theo
    private Instant nextRunAt;

    // optional
    private Integer maxRuns;
    private Integer runCount;

    private Instant createdAt;
    private Instant updatedAt;
}
