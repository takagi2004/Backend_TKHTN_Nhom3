package nhung.example.nhung.command.warning;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class EmergencyRequest {
    private boolean enabled;
    private String reason;
}

