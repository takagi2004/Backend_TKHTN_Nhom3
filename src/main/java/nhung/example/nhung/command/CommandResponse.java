package nhung.example.nhung.command;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CommandResponse {
    private Long id;
    private String gatewayId;
    private String deviceId;
    private String cmd;
    private String payload;
    private String status; // PENDING/SENT...
}

