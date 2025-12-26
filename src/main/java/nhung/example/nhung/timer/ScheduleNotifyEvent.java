package nhung.example.nhung.timer;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ScheduleNotifyEvent {
    private String kind;      // "SCHEDULE_TRIGGER"
    private Long scheduleId;
    private String gatewayId;
    private String deviceId;
    private String cmd;
    private String payload;
    private String at;        // ISO instant string
    private String message;   // text hiển thị
}

