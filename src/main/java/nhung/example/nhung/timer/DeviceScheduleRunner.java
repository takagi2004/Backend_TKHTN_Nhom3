package nhung.example.nhung.timer;

import nhung.example.nhung.enity.ActivityLogEntity;
import nhung.example.nhung.enity.DeviceCommandEntity;
import nhung.example.nhung.enity.DeviceScheduleEntity;
import nhung.example.nhung.repository.ActivityLogRepository;
import nhung.example.nhung.repository.DeviceCommandRepository;
import nhung.example.nhung.repository.DeviceScheduleRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;

@Service
public class DeviceScheduleRunner {

    private final DeviceScheduleRepository schedRepo;
    private final DeviceCommandRepository commandRepo;
    private final ActivityLogRepository activityRepo;

    // ✅ thêm hub để push notify (SSE)
    private final ScheduleNotifyHub notifyHub;

    private static final ZoneId ZONE_VN = ZoneId.of("Asia/Ho_Chi_Minh");

    public DeviceScheduleRunner(DeviceScheduleRepository schedRepo,
                                DeviceCommandRepository commandRepo,
                                ActivityLogRepository activityRepo,
                                ScheduleNotifyHub notifyHub) {
        this.schedRepo = schedRepo;
        this.commandRepo = commandRepo;
        this.activityRepo = activityRepo;
        this.notifyHub = notifyHub;
    }

    private static void rejectDoor(String cmd) {
        String c = cmd == null ? "" : cmd.trim().toUpperCase();
        if (c.startsWith("DOOR_")) throw new IllegalArgumentException("Không hỗ trợ hẹn giờ cho cửa (DOOR_*)");
    }

    private Instant nextDailyAt(int minuteOfDay) {
        LocalTime t = LocalTime.of(minuteOfDay / 60, minuteOfDay % 60);
        LocalDate today = LocalDate.now(ZONE_VN);
        return ZonedDateTime.of(today, t, ZONE_VN).plusDays(1).toInstant();
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void tick() {
        Instant now = Instant.now();

        List<DeviceScheduleEntity> due = schedRepo
                .findTop200ByStatusAndNextRunAtLessThanEqualOrderByNextRunAtAsc(
                        DeviceScheduleEntity.Status.ACTIVE, now
                );

        for (DeviceScheduleEntity s : due) {
            rejectDoor(s.getCmd());

            int runCount = s.getRunCount() == null ? 0 : s.getRunCount();
            if (s.getMaxRuns() != null && runCount >= s.getMaxRuns()) {
                s.setStatus(DeviceScheduleEntity.Status.PAUSED);
                s.setNextRunAt(null);
                s.setUpdatedAt(now);
                schedRepo.save(s);
                continue;
            }

            String cmd = s.getCmd();
            String payload = (s.getPayload() == null || s.getPayload().isBlank()) ? cmd : s.getPayload();

            // enqueue lệnh như createCommand
            commandRepo.save(DeviceCommandEntity.builder()
                    .gatewayId(s.getGatewayId())
                    .deviceId(s.getDeviceId())
                    .cmd(cmd)
                    .payload(payload)
                    .status(DeviceCommandEntity.Status.PENDING)
                    .createdAt(now)
                    .build());

            // log nhẹ
            activityRepo.save(ActivityLogEntity.builder()
                    .gatewayId(s.getGatewayId())
                    .deviceId(s.getDeviceId())
                    .actionType(ActivityLogEntity.ActionType.CHAT_MESSAGE)
                    .targetType(ActivityLogEntity.TargetType.SYSTEM)
                    .detail("SCHEDULE trigger id=" + s.getId() + " cmd=" + cmd + " payload=" + payload)
                    .createdAt(now)
                    .build());

            // ✅ push notify cho frontend ngay khi schedule chạy
            notifyHub.publish(
                    s.getGatewayId(),
                    s.getDeviceId(),
                    ScheduleNotifyEvent.builder()
                            .kind("SCHEDULE_TRIGGER")
                            .scheduleId(s.getId())
                            .gatewayId(s.getGatewayId())
                            .deviceId(s.getDeviceId())
                            .cmd(cmd)
                            .payload(payload)
                            .at(now.toString())
                            .message("⏰ Lịch chạy: " + cmd)
                            .build()
            );

            s.setRunCount(runCount + 1);

            if (s.getType() == DeviceScheduleEntity.Type.ONE_TIME) {
                s.setStatus(DeviceScheduleEntity.Status.PAUSED);
                s.setNextRunAt(null);
            } else {
                s.setNextRunAt(nextDailyAt(s.getMinuteOfDay()));
            }

            s.setUpdatedAt(now);
            schedRepo.save(s);
        }
    }
}
