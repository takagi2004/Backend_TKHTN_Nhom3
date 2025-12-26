package nhung.example.nhung.command;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class TelemetryRequest {
    private String gatewayId;
    private String deviceId;
    private String rawLine;
}

