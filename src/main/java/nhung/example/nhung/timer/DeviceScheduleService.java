package nhung.example.nhung.timer;

import nhung.example.nhung.enity.DeviceScheduleEntity;
import nhung.example.nhung.repository.DeviceScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;

@Service
public class DeviceScheduleService {

    private final DeviceScheduleRepository schedRepo;

    public DeviceScheduleService(DeviceScheduleRepository schedRepo) {
        this.schedRepo = schedRepo;
    }

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");
    private static final ZoneId ZONE_VN = ZoneId.of("Asia/Ho_Chi_Minh");

    private static String trim(String s) { return s == null ? "" : s.trim(); }

    private static String payloadOrCmd(String payload, String cmd) {
        return (payload == null || payload.isBlank()) ? cmd : payload;
    }

    private static void rejectDoor(String cmd) {
        String c = cmd == null ? "" : cmd.trim().toUpperCase();
        if (c.startsWith("DOOR_")) {
            throw new IllegalArgumentException("Không hỗ trợ hẹn giờ cho cửa (DOOR_*)");
        }
    }

    private Instant computeNextRunAt(DeviceScheduleEntity e) {
        Instant now = Instant.now();

        if (e.getType() == DeviceScheduleEntity.Type.ONE_TIME) {
            return e.getRunAt();
        }

        int m = e.getMinuteOfDay();
        LocalTime t = LocalTime.of(m / 60, m % 60);

        LocalDate today = LocalDate.now(ZONE_VN);
        ZonedDateTime zdt = ZonedDateTime.of(today, t, ZONE_VN);

        Instant candidate = zdt.toInstant();
        if (!candidate.isAfter(now)) candidate = zdt.plusDays(1).toInstant();
        return candidate;
    }

    private int parseMinuteOfDay(String s) {
        if (s == null) throw new IllegalArgumentException("time is required");
        String t = s.trim();

        // Accept both "1:25" and "01:25"
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .appendValue(java.time.temporal.ChronoField.HOUR_OF_DAY, 1, 2, java.time.format.SignStyle.NOT_NEGATIVE)
                .appendLiteral(':')
                .appendValue(java.time.temporal.ChronoField.MINUTE_OF_HOUR, 2)
                .toFormatter();

        LocalTime lt = LocalTime.parse(t, fmt);
        return lt.getHour() * 60 + lt.getMinute();
    }


    private ScheduleResponse toDto(DeviceScheduleEntity e) {
        return ScheduleResponse.builder()
                .id(e.getId())
                .gatewayId(e.getGatewayId())
                .deviceId(e.getDeviceId())
                .cmd(e.getCmd())
                .payload(e.getPayload())
                .type(e.getType().name())
                .status(e.getStatus().name())
                .nextRunAt(e.getNextRunAt() == null ? null : e.getNextRunAt().toString())
                .build();
    }

    // ===== ADD =====
    @Transactional
    public ScheduleResponse create(ScheduleCreateRequest req) {
        String gw = trim(req.getGatewayId());
        String dev = trim(req.getDeviceId());
        String cmd = trim(req.getCmd());

        if (gw.isBlank() || dev.isBlank() || cmd.isBlank()) {
            throw new IllegalArgumentException("gatewayId/deviceId/cmd không được trống");
        }

        rejectDoor(cmd);

        DeviceScheduleEntity.Type type = DeviceScheduleEntity.Type.valueOf(trim(req.getType()).toUpperCase());

        DeviceScheduleEntity e = DeviceScheduleEntity.builder()
                .gatewayId(gw)
                .deviceId(dev)
                .cmd(cmd) // giữ nguyên cho LCD (không upper)
                .payload(payloadOrCmd(req.getPayload(), cmd))
                .type(type)
                .status(DeviceScheduleEntity.Status.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .maxRuns(req.getMaxRuns())
                .runCount(0)
                .build();

        if (type == DeviceScheduleEntity.Type.ONE_TIME) {
            if (req.getRunAt() == null || req.getRunAt().isBlank()) {
                throw new IllegalArgumentException("ONE_TIME cần runAt (ISO-8601, ví dụ 2025-12-20T10:30:00Z)");
            }
            e.setRunAt(Instant.parse(req.getRunAt()));
            e.setMinuteOfDay(null);
        } else {
            if (req.getTime() == null || req.getTime().isBlank()) {
                throw new IllegalArgumentException("DAILY_TIME cần time HH:mm");
            }
            e.setMinuteOfDay(parseMinuteOfDay(req.getTime()));
            e.setRunAt(null);
        }

        e.setNextRunAt(computeNextRunAt(e));
        return toDto(schedRepo.save(e));
    }

    // ===== EDIT (SỬA) =====
    @Transactional
    public ScheduleResponse update(Long id, ScheduleCreateRequest req) {
        DeviceScheduleEntity e = schedRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found: " + id));

        String gw = trim(req.getGatewayId());
        String dev = trim(req.getDeviceId());
        String cmd = trim(req.getCmd());

        if (gw.isBlank() || dev.isBlank() || cmd.isBlank()) {
            throw new IllegalArgumentException("gatewayId/deviceId/cmd không được trống");
        }

        rejectDoor(cmd);

        DeviceScheduleEntity.Type type = DeviceScheduleEntity.Type.valueOf(trim(req.getType()).toUpperCase());

        e.setGatewayId(gw);
        e.setDeviceId(dev);
        e.setCmd(cmd);
        e.setPayload(payloadOrCmd(req.getPayload(), cmd));
        e.setType(type);
        e.setMaxRuns(req.getMaxRuns());

        if (type == DeviceScheduleEntity.Type.ONE_TIME) {
            if (req.getRunAt() == null || req.getRunAt().isBlank()) {
                throw new IllegalArgumentException("ONE_TIME cần runAt");
            }
            e.setRunAt(Instant.parse(req.getRunAt()));
            e.setMinuteOfDay(null);
        } else {
            if (req.getTime() == null || req.getTime().isBlank()) {
                throw new IllegalArgumentException("DAILY_TIME cần time HH:mm");
            }
            e.setMinuteOfDay(parseMinuteOfDay(req.getTime()));
            e.setRunAt(null);
        }

        // sau khi sửa thì tính lại nextRunAt
        e.setNextRunAt(computeNextRunAt(e));
        e.setUpdatedAt(Instant.now());

        return toDto(schedRepo.save(e));
    }

    // ===== DELETE (XÓA) =====
    @Transactional
    public void delete(Long id) {
        schedRepo.deleteById(id);
    }

    // ===== PAUSE/RESUME =====
    @Transactional
    public void pause(Long id) {
        var e = schedRepo.findById(id).orElseThrow();
        e.setStatus(DeviceScheduleEntity.Status.PAUSED);
        e.setUpdatedAt(Instant.now());
        schedRepo.save(e);
    }

    @Transactional
    public void resume(Long id) {
        var e = schedRepo.findById(id).orElseThrow();
        rejectDoor(e.getCmd());

        e.setStatus(DeviceScheduleEntity.Status.ACTIVE);
        e.setNextRunAt(computeNextRunAt(e));
        e.setUpdatedAt(Instant.now());
        schedRepo.save(e);
    }

    // ===== LIST =====
    @Transactional(readOnly = true)
    public List<ScheduleResponse> list(String gatewayId, String deviceId) {
        List<DeviceScheduleEntity> rows;
        if (gatewayId == null || gatewayId.isBlank()) {
            rows = schedRepo.findAll();
        } else if (deviceId == null || deviceId.isBlank()) {
            rows = schedRepo.findByGatewayIdOrderByIdDesc(gatewayId.trim());
        } else {
            rows = schedRepo.findByGatewayIdAndDeviceIdOrderByIdDesc(gatewayId.trim(), deviceId.trim());
        }
        return rows.stream().map(this::toDto).toList();
    }
    @Transactional
    public List<ScheduleResponse> createBatch(ScheduleBatchRequest req) {
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new IllegalArgumentException("items không được trống");
        }

        return req.getItems().stream().map(it -> create(
                ScheduleCreateRequest.builder()
                        .gatewayId(req.getGatewayId())
                        .deviceId(req.getDeviceId())
                        .cmd(it.getCmd())
                        .payload(it.getPayload())
                        .type("DAILY_TIME")
                        .time(it.getTime())
                        .maxRuns(it.getMaxRuns())
                        .build()
        )).toList();
    }

}
