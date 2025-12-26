package nhung.example.nhung.command;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CreateCommandRequest {
    private String gatewayId; // "gw-1"
    private String deviceId;  // "arduino-1"
    private String cmd;       // "PUMP_ON"
    private String payload;   // "PUMP_ON" (có thể null => backend tự set = cmd)
}
