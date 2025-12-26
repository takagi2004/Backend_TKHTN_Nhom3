package nhung.example.nhung.admin.dto;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter @Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceStatusResponse {

    private Instant serverTime;

    private List<LightStatus> lights;
    private List<DoorStatus> doors;
    private List<PumpStatus> pumps;
    private List<FanStatus> fans;
    private List<HornStatus> horns;
    private List<LcdStatus> lcds;

    private TemperatureStatus temperature;
    private GatewayHealth gateway;

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class GatewayHealth {
        private String gatewayId;
        private boolean online;
        private Instant lastTelemetryAt;
        private long secondsSinceLastTelemetry;
    }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LightStatus { private Long id; private int index; private boolean isOn; private Integer brightness; }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DoorStatus { private Long id; private String state; private boolean locked; }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PumpStatus { private Long id; private boolean isOn; private Integer speed; }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class FanStatus { private Long id; private boolean isOn; private Integer level; }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class HornStatus { private Long id; private boolean isOn; private Integer volume; private Integer durationMs; }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LcdStatus { private Long id; private Integer index; private String line1; private String line2; private boolean backlight; }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TemperatureStatus { private Double value; private String unit; private Instant measuredAt; }
}
