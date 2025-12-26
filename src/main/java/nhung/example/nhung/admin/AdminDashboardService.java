package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.DeviceStatusResponse;
import nhung.example.nhung.admin.dto.OnlineUsersResponse;
import nhung.example.nhung.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.stream.Collectors;

@Service
public class AdminDashboardService {

    private final LightRepository lightRepo;
    private final DoorRepository doorRepo;
    private final PumpRepository pumpRepo;
    private final FanRepository fanRepo;
    private final HornRepository hornRepo;
    private final LcdTextRepository lcdRepo;
    private final TemperatureRepository tempRepo;

    private final DeviceTelemetryRepository telemetryRepo;
    private final UserSessionRepository sessionRepo;

    public AdminDashboardService(LightRepository lightRepo,
                                 DoorRepository doorRepo,
                                 PumpRepository pumpRepo,
                                 FanRepository fanRepo,
                                 HornRepository hornRepo,
                                 LcdTextRepository lcdRepo,
                                 TemperatureRepository tempRepo,
                                 DeviceTelemetryRepository telemetryRepo,
                                 UserSessionRepository sessionRepo) {
        this.lightRepo = lightRepo;
        this.doorRepo = doorRepo;
        this.pumpRepo = pumpRepo;
        this.fanRepo = fanRepo;
        this.hornRepo = hornRepo;
        this.lcdRepo = lcdRepo;
        this.tempRepo = tempRepo;
        this.telemetryRepo = telemetryRepo;
        this.sessionRepo = sessionRepo;
    }

    @Transactional(readOnly = true)
    public DeviceStatusResponse deviceStatus(String gatewayId) {
        Instant now = Instant.now();

        var lights = lightRepo.findAll().stream()
                .map(l -> DeviceStatusResponse.LightStatus.builder()
                        .id(l.getId())
                        .index(l.getIndex())
                        .isOn(l.isOn())
                        .brightness(l.getBrightness())
                        .build())
                .collect(Collectors.toList());

        var doors = doorRepo.findAll().stream()
                .map(d -> DeviceStatusResponse.DoorStatus.builder()
                        .id(d.getId())
                        .state(d.getState().name())
                        .locked(d.isLocked())
                        .build())
                .collect(Collectors.toList());

        var pumps = pumpRepo.findAll().stream()
                .map(p -> DeviceStatusResponse.PumpStatus.builder()
                        .id(p.getId())
                        .isOn(p.isOn())
                        .speed(p.getSpeed())
                        .build())
                .collect(Collectors.toList());

        var fans = fanRepo.findAll().stream()
                .map(f -> DeviceStatusResponse.FanStatus.builder()
                        .id(f.getId())
                        .isOn(f.isOn())
                        .level(f.getLevel())
                        .build())
                .collect(Collectors.toList());

        var horns = hornRepo.findAll().stream()
                .map(h -> DeviceStatusResponse.HornStatus.builder()
                        .id(h.getId())
                        .isOn(h.isOn())
                        .volume(h.getVolume())
                        .durationMs(h.getDurationMs())
                        .build())
                .collect(Collectors.toList());

        var lcds = lcdRepo.findAll().stream()
                .map(x -> DeviceStatusResponse.LcdStatus.builder()
                        .id(x.getId())
                        .index(x.getIndex())
                        .line1(x.getLine1())
                        .line2(x.getLine2())
                        .backlight(x.isBacklight())
                        .build())
                .collect(Collectors.toList());

        var temp = tempRepo.findTopByOrderByMeasuredAtDesc()
                .map(t -> DeviceStatusResponse.TemperatureStatus.builder()
                        .value(t.getValue())
                        .unit(t.getUnit())
                        .measuredAt(t.getMeasuredAt())
                        .build())
                .orElse(null);

        // gateway online/offline theo last telemetry
        DeviceStatusResponse.GatewayHealth gh = null;
        if (gatewayId != null && !gatewayId.isBlank()) {
            var last = telemetryRepo.findTop1ByGatewayIdOrderByCreatedAtDesc(gatewayId).orElse(null);
            if (last != null) {
                long sec = Duration.between(last.getCreatedAt(), now).getSeconds();
                boolean online = sec <= 30; // ✅ threshold (tùy chỉnh)
                gh = DeviceStatusResponse.GatewayHealth.builder()
                        .gatewayId(gatewayId)
                        .online(online)
                        .lastTelemetryAt(last.getCreatedAt())
                        .secondsSinceLastTelemetry(sec)
                        .build();
            } else {
                gh = DeviceStatusResponse.GatewayHealth.builder()
                        .gatewayId(gatewayId)
                        .online(false)
                        .lastTelemetryAt(null)
                        .secondsSinceLastTelemetry(Long.MAX_VALUE)
                        .build();
            }
        }

        return DeviceStatusResponse.builder()
                .serverTime(now)
                .lights(lights)
                .doors(doors)
                .pumps(pumps)
                .fans(fans)
                .horns(horns)
                .lcds(lcds)
                .temperature(temp)
                .gateway(gh)
                .build();
    }

    @Transactional(readOnly = true)
    public OnlineUsersResponse onlineUsers(long windowSeconds) {
        Instant now = Instant.now();
        Instant after = now.minusSeconds(windowSeconds);

        var latestSessions = sessionRepo.findLatestSessionPerUserOnline(after);

        return OnlineUsersResponse.builder()
                .serverTime(now)
                .onlineCount(latestSessions.size())
                .totalSessionsRecent(sessionRepo.countByLastSeenAtAfter(after))
                .users(latestSessions.stream().map(s -> OnlineUsersResponse.OnlineUser.builder()
                        .userId(s.getUserId())
                        .username(s.getUsername())
                        .lastSeenAt(s.getLastSeenAt())
                        .ip(s.getIp())
                        .userAgent(s.getUserAgent())
                        .build()).collect(Collectors.toList()))
                .build();
    }
}
