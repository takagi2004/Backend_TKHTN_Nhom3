package nhung.example.nhung.admin.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AdminEnqueueCommandRequest {
    private String gatewayId;
    private String deviceId;
    private String cmd;
    private String payload; // optional
}
