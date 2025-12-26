package nhung.example.nhung.timer;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ScheduleResponse {
    private Long id;
    private String gatewayId;
    private String deviceId;
    private String cmd;
    private String payload;
    private String type;
    private String status;
    private String nextRunAt;
}

