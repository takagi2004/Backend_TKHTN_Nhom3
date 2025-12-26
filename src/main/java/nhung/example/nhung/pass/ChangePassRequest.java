package nhung.example.nhung.pass;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ChangePassRequest {
    private String gatewayId;   // "gw-1"
    private String deviceId;    // "arduino-2" (cửa nằm COM4)
    private String newPass;     // "123456"
}

