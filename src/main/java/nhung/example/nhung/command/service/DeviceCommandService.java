package nhung.example.nhung.command.service;

import nhung.example.nhung.command.AckRequest;
import nhung.example.nhung.command.CommandResponse;
import nhung.example.nhung.command.CreateCommandRequest;
import nhung.example.nhung.command.TelemetryRequest;
import nhung.example.nhung.enity.ActivityLogEntity;
import nhung.example.nhung.enity.DeviceCommandEntity;
import nhung.example.nhung.enity.DeviceTelemetryEntity;
import nhung.example.nhung.enity.UserEntity;
import nhung.example.nhung.pass.ChangePassRequest;
import nhung.example.nhung.repository.ActivityLogRepository;
import nhung.example.nhung.repository.DeviceCommandRepository;
import nhung.example.nhung.repository.DeviceTelemetryRepository;
import nhung.example.nhung.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class DeviceCommandService {

    private final DeviceCommandRepository commandRepo;
    private final DeviceTelemetryRepository telemetryRepo;
    private final ActivityLogRepository activityRepo;

    private final UserRepository userRepo;

    public DeviceCommandService(DeviceCommandRepository commandRepo,
                                DeviceTelemetryRepository telemetryRepo,
                                ActivityLogRepository activityRepo,
                                UserRepository userRepo) {
        this.commandRepo = commandRepo;
        this.telemetryRepo = telemetryRepo;
        this.activityRepo = activityRepo;
        this.userRepo = userRepo;
    }


    // ====== helper: cmd -> meta ======
    private static class CmdMeta {
        ActivityLogEntity.ActionType actionType;
        ActivityLogEntity.TargetType targetType;
        Integer targetIndex;
        Long targetId;
    }

    private CmdMeta parseCmdMeta(String cmd) {
        CmdMeta m = new CmdMeta();
        String c = (cmd == null) ? "" : cmd.trim().toUpperCase();

        // LIGHT
        if (c.startsWith("LIGHT") && (c.endsWith("_ON") || c.endsWith("_OFF"))) {
            m.targetType = ActivityLogEntity.TargetType.LIGHT;
            m.actionType = c.endsWith("_ON") ? ActivityLogEntity.ActionType.LIGHT_ON : ActivityLogEntity.ActionType.LIGHT_OFF;

            // LIGHT1_ON -> 1
            try {
                String n = c.replace("LIGHT", "");
                n = n.substring(0, 1);
                m.targetIndex = Integer.parseInt(n);
            } catch (Exception ignored) {
                m.targetIndex = null;
            }
            return m;
        }

        // LEDA1_ON/OFF -> coi như đèn số 4 (tùy bạn mapping)
        if (c.startsWith("LEDA") && (c.endsWith("_ON") || c.endsWith("_OFF"))) {
            m.targetType = ActivityLogEntity.TargetType.LIGHT;
            m.actionType = c.endsWith("_ON") ? ActivityLogEntity.ActionType.LIGHT_ON : ActivityLogEntity.ActionType.LIGHT_OFF;
            m.targetIndex = 4;
            return m;
        }

        // PUMP
        if ("PUMP_ON".equals(c) || "PUMP_OFF".equals(c)) {
            m.targetType = ActivityLogEntity.TargetType.PUMP;
            m.actionType = "PUMP_ON".equals(c) ? ActivityLogEntity.ActionType.PUMP_ON : ActivityLogEntity.ActionType.PUMP_OFF;
            return m;
        }

        // FAN
        if ("FAN_ON".equals(c) || "FAN_OFF".equals(c)) {
            m.targetType = ActivityLogEntity.TargetType.FAN;
            m.actionType = "FAN_ON".equals(c) ? ActivityLogEntity.ActionType.FAN_ON : ActivityLogEntity.ActionType.FAN_OFF;
            return m;
        }

        // DOOR
        if ("DOOR_OPEN".equals(c) || "DOOR_LOCK".equals(c) || "DOOR_UNLOCK".equals(c) || "DOOR_CLOSE".equals(c)) {
            m.targetType = ActivityLogEntity.TargetType.DOOR;
            m.actionType = switch (c) {
                case "DOOR_OPEN" -> ActivityLogEntity.ActionType.DOOR_OPEN;
                case "DOOR_CLOSE" -> ActivityLogEntity.ActionType.DOOR_CLOSE;
                case "DOOR_UNLOCK" -> ActivityLogEntity.ActionType.DOOR_UNLOCK;
                default -> ActivityLogEntity.ActionType.DOOR_LOCK;
            };
            return m;
        }

        // HORN / ALARM
        if ("ALARM_ON".equals(c) || "ALARM_OFF".equals(c) || "HORN_ON".equals(c) || "HORN_OFF".equals(c)) {
            m.targetType = ActivityLogEntity.TargetType.HORN;
            boolean on = c.endsWith("_ON");
            m.actionType = on ? ActivityLogEntity.ActionType.HORN_ON : ActivityLogEntity.ActionType.HORN_OFF;
            return m;
        }

        // LCD payload kiểu "1:abc" hoặc "2:abc" (nếu bạn dùng)
        if (c.startsWith("LCD") || c.contains(":")) {
            // bạn tuỳ chỉnh: nếu cmd của bạn thực sự là "LCD_SET" thì đổi lại
            m.targetType = ActivityLogEntity.TargetType.LCD;
            m.actionType = ActivityLogEntity.ActionType.LCD_SET_TEXT;
            return m;
        }

        // default
        m.targetType = ActivityLogEntity.TargetType.SYSTEM;
        m.actionType = ActivityLogEntity.ActionType.CHAT_MESSAGE;
        return m;
    }

    @Transactional
    public CommandResponse createCommand(CreateCommandRequest req) {
        String payload = (req.getPayload() == null || req.getPayload().isBlank())
                ? req.getCmd()
                : req.getPayload();

        Instant now = Instant.now();

        DeviceCommandEntity saved = commandRepo.save(DeviceCommandEntity.builder()
                .gatewayId(req.getGatewayId())
                .deviceId(req.getDeviceId())
                .cmd(req.getCmd())
                .payload(payload)
                .status(DeviceCommandEntity.Status.PENDING)
                .createdAt(now)
                .build());

        CmdMeta meta = parseCmdMeta(req.getCmd());

        // ✅ log đúng target thay vì SYSTEM
        UserEntity actor = currentUserOrNull();

        activityRepo.save(ActivityLogEntity.builder()
                .user(actor) // ✅ gắn người thực hiện
                .gatewayId(req.getGatewayId())
                .deviceId(req.getDeviceId())
                .actionType(meta.actionType)
                .targetType(meta.targetType)
                .targetIndex(meta.targetIndex)
                .targetId(meta.targetId)
                .detail("REMOTE_CMD queued: cmd=" + req.getCmd() + ", payload=" + payload)
                .createdAt(now)
                .build());


        return toDto(saved);
    }

    @Transactional
    public Optional<CommandResponse> getNextPending(String gatewayId) {
        return commandRepo.findFirstByGatewayIdAndStatusOrderByCreatedAtAsc(
                gatewayId, DeviceCommandEntity.Status.PENDING
        ).map(this::toDto);
    }

    @Transactional
    public void ack(String gatewayId, Long cmdId, AckRequest req) {
        DeviceCommandEntity c = commandRepo.findById(cmdId)
                .orElseThrow(() -> new IllegalArgumentException("Command not found: " + cmdId));

        if (!c.getGatewayId().equals(gatewayId)) {
            throw new IllegalArgumentException("Gateway mismatch");
        }

        DeviceCommandEntity.Status newStatus = DeviceCommandEntity.Status.valueOf(req.getStatus());
        c.setStatus(newStatus);
        c.setNote(req.getNote());

        Instant now = Instant.now();
        if (newStatus == DeviceCommandEntity.Status.SENT) c.setSentAt(now);
        if (newStatus == DeviceCommandEntity.Status.DONE || newStatus == DeviceCommandEntity.Status.FAILED) c.setDoneAt(now);

        commandRepo.save(c);

        // ✅ ack cũng log (để timeline “DONE/FAILED” thấy được)
        CmdMeta meta = parseCmdMeta(c.getCmd());
        UserEntity actor = currentUserOrNull();

        activityRepo.save(ActivityLogEntity.builder()
                .user(actor) // ✅
                .gatewayId(c.getGatewayId())
                .deviceId(c.getDeviceId())
                .actionType(meta.actionType)
                .targetType(meta.targetType)
                .targetIndex(meta.targetIndex)
                .targetId(meta.targetId)
                .detail("CMD " + cmdId + " -> " + newStatus + " note=" + req.getNote())
                .createdAt(now)
                .build());

    }

    @Transactional
    public void ingestTelemetry(TelemetryRequest req) {
        Instant now = Instant.now();

        telemetryRepo.save(DeviceTelemetryEntity.builder()
                .gatewayId(req.getGatewayId())
                .deviceId(req.getDeviceId())
                .rawLine(req.getRawLine())
                .createdAt(now)
                .build());

        // ✅ telemetry log (để admin thấy timeline)
        activityRepo.save(ActivityLogEntity.builder()
                .gatewayId(req.getGatewayId())
                .deviceId(req.getDeviceId())
                .actionType(ActivityLogEntity.ActionType.TEMPERATURE_UPDATE) // hoặc custom
                .targetType(ActivityLogEntity.TargetType.SYSTEM) // telemetry là system
                .detail("TEL raw=" + req.getRawLine())
                .createdAt(now)
                .build());
    }

    private CommandResponse toDto(DeviceCommandEntity e) {
        return CommandResponse.builder()
                .id(e.getId())
                .gatewayId(e.getGatewayId())
                .deviceId(e.getDeviceId())
                .cmd(e.getCmd())
                .payload(e.getPayload())
                .status(e.getStatus().name())
                .build();
    }

    @Transactional(readOnly = true)
    public List<DeviceTelemetryEntity> latest(String gatewayId, String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            return telemetryRepo.findTop50ByGatewayIdOrderByCreatedAtDesc(gatewayId);
        }
        return telemetryRepo.findTop50ByGatewayIdAndDeviceIdOrderByCreatedAtDesc(gatewayId, deviceId);
    }
    private UserEntity currentUserOrNull() {
        try {
            var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) return null;
            Object principal = auth.getPrincipal();
            String username = principal instanceof org.springframework.security.core.userdetails.UserDetails
                    ? ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername()
                    : String.valueOf(principal);

            return userRepo.findByUsername(username).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
    @Transactional
    public CommandResponse changePass(ChangePassRequest req) {
        String gw = req.getGatewayId() == null ? "" : req.getGatewayId().trim();
        String dev = req.getDeviceId() == null ? "" : req.getDeviceId().trim();
        String pass = req.getNewPass() == null ? "" : req.getNewPass().trim();

        if (gw.isBlank() || dev.isBlank() || pass.isBlank()) {
            throw new IllegalArgumentException("gatewayId/deviceId/newPass không được trống");
        }
        if (!pass.matches("\\d{6}")) {
            throw new IllegalArgumentException("Pass phải đúng 6 chữ số");
        }

        // Lệnh mà WinForms đang dùng:
        // PASS_SET 123456
        String cmd = "PASS_SET";
        String payload = "PASS_SET " + pass;

        Instant now = Instant.now();

        DeviceCommandEntity saved = commandRepo.save(DeviceCommandEntity.builder()
                .gatewayId(gw)
                .deviceId(dev)
                .cmd(cmd)
                .payload(payload)
                .status(DeviceCommandEntity.Status.PENDING)
                .createdAt(now)
                .build());

        // log activity (tuỳ bạn map ActionType nào)
        UserEntity actor = currentUserOrNull();
        activityRepo.save(ActivityLogEntity.builder()
                .user(actor)
                .gatewayId(gw)
                .deviceId(dev)
                .actionType(ActivityLogEntity.ActionType.CHAT_MESSAGE)
                .targetType(ActivityLogEntity.TargetType.SYSTEM)
                .detail("CHANGE_PASS queued: " + payload)
                .createdAt(now)
                .build());

        return toDto(saved);
    }


}
