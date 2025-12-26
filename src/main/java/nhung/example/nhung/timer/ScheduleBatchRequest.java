package nhung.example.nhung.timer;

import lombok.*;

import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ScheduleBatchRequest {
    private String gatewayId;
    private String deviceId;
    private List<Item> items;

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Item {
        private String time;    // "8:00" hoặc "08:00"
        private String cmd;     // LIGHT1_ON / LIGHT1_OFF / "1:HELLO" ...
        private String payload; // optional
        private Integer maxRuns; // optional
    }
}

