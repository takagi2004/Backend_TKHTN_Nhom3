package nhung.example.nhung.timer;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ScheduleCreateRequest {
    private String gatewayId;
    private String deviceId;

    private String cmd;     // "LIGHT1_ON" / "1:KHAN CAP" ...
    private String payload; // optional

    private String type;    // ONE_TIME | DAILY_TIME

    // ONE_TIME: "2025-12-20T10:30:00Z"
    private String runAt;

    // DAILY_TIME: "HH:mm" (giờ VN)
    private String time;

    // optional
    private Integer maxRuns;
}
