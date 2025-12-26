package nhung.example.nhung.command.warning;

import nhung.example.nhung.enity.DeviceCommandEntity;
import nhung.example.nhung.enity.EmergencyStateEntity;
import nhung.example.nhung.login_register.register.MailService;
import nhung.example.nhung.repository.DeviceCommandRepository;
import nhung.example.nhung.repository.EmergencyStateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class EmergencyService {

    private final DeviceCommandRepository commandRepo;
    private final MailService mailService;
    private final EmergencyStateRepository emergencyStateRepo;
    private final EmergencyStateService emergencyStateService;

    public EmergencyService(DeviceCommandRepository commandRepo,
                            MailService mailService,
                            EmergencyStateRepository emergencyStateRepo,
                            EmergencyStateService emergencyStateService) {
        this.commandRepo = commandRepo;
        this.mailService = mailService;
        this.emergencyStateRepo = emergencyStateRepo;
        this.emergencyStateService = emergencyStateService;
    }

    @Transactional
    public void trigger(String gatewayId, EmergencyRequest req, List<String> emails) {

        // ✅ cập nhật state cho scheduler blink biết bật/tắt
        emergencyStateService.set(req.isEnabled(), gatewayId);

        if (!req.isEnabled()) {
            // ====== TẮT EMERGENCY ======
            emergencyStateRepo.save(EmergencyStateEntity.builder()
                    .enabled(false)
                    .reason(req.getReason() == null ? "OFF" : req.getReason())
                    .startedAt(Instant.now())
                    .build());

            // ✅ xóa backlog đèn/còi còn PENDING để tắt ăn ngay
            commandRepo.deletePendingLights(gatewayId, "arduino-2");
            commandRepo.deletePendingAlarm(gatewayId, "arduino-2"); // optional

            // gửi OFF để đảm bảo trạng thái cuối cùng
            enqueue(gatewayId, "arduino-2", "ALARM_OFF");
            enqueue(gatewayId, "arduino-2", "LIGHT1_OFF");
            enqueue(gatewayId, "arduino-2", "LIGHT2_OFF");
            enqueue(gatewayId, "arduino-2", "LIGHT3_OFF");
            enqueue(gatewayId, "arduino-2", "LIGHT4_OFF");

            // (optional) LCD về bình thường nếu bạn muốn:
             enqueue(gatewayId, "arduino-1", "1:Đã Bình Thường");
             enqueue(gatewayId, "arduino-1", "2:Đã Bình Thường");
             enqueue(gatewayId, "arduino-2", "1:Đã Bình Thường");
             enqueue(gatewayId, "arduino-2", "2:Đã Bình Thường");

            return;
        }

        // ====== BẬT EMERGENCY ======
        emergencyStateRepo.save(EmergencyStateEntity.builder()
                .enabled(true)
                .reason(req.getReason())
                .startedAt(Instant.now())
                .build());

        // gửi mail
        String subject = "⚠️ TÌNH TRẠNG KHẨN CẤP";
        String body = "Hệ thống đang ở trạng thái KHẨN CẤP.\n"
                + "Gateway: " + gatewayId + "\n"
                + "Lý do: " + (req.getReason() == null ? "" : req.getReason()) + "\n"
                + "Thời gian: " + Instant.now();

        for (String to : emails) {
            mailService.sendEmergencyEmail(to, subject, body);
        }

        // dừng các thiết bị khác (trừ đèn + còi)
        enqueue(gatewayId, "arduino-2", "PUMP_OFF");
        enqueue(gatewayId, "arduino-2", "FAN_OFF");
        enqueue(gatewayId, "arduino-2", "DOOR_LOCK");

        // còi ON liên tục
        enqueue(gatewayId, "arduino-2", "ALARM_ON");

        // LCD: cả 2 LCD đều "KHAN CAP"
        enqueue(gatewayId, "arduino-1", "1:KHAN CAP");
        enqueue(gatewayId, "arduino-1", "2:KHAN CAP");
        enqueue(gatewayId, "arduino-2", "1:KHAN CAP");
        enqueue(gatewayId, "arduino-2", "2:KHAN CAP");

        // blink do scheduler riêng đảm nhiệm
    }

    private void enqueue(String gatewayId, String deviceId, String cmd) {
        commandRepo.save(DeviceCommandEntity.builder()
                .gatewayId(gatewayId)
                .deviceId(deviceId)
                .cmd(cmd)
                .payload(cmd)
                .status(DeviceCommandEntity.Status.PENDING)
                .createdAt(Instant.now())
                .build());
    }
}
