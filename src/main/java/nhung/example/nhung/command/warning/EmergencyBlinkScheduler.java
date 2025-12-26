package nhung.example.nhung.command.warning;

import nhung.example.nhung.enity.DeviceCommandEntity;
import nhung.example.nhung.repository.DeviceCommandRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class EmergencyBlinkScheduler {

    private final DeviceCommandRepository commandRepo;
    private final EmergencyStateService emergencyStateService;

    private boolean blinkOn = false;

    public EmergencyBlinkScheduler(DeviceCommandRepository commandRepo,
                                   EmergencyStateService emergencyStateService) {
        this.commandRepo = commandRepo;
        this.emergencyStateService = emergencyStateService;
    }

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void tick() {
        var st = emergencyStateService.getCurrent();
        if (st == null || !st.enabled()) return;

        String gw = st.gatewayId();
        String dev = "arduino-2"; // đèn nằm COM4

        blinkOn = !blinkOn;

        enqueueIfNotPending(gw, dev, blinkOn ? "LIGHT1_ON" : "LIGHT1_OFF");
        enqueueIfNotPending(gw, dev, blinkOn ? "LIGHT2_ON" : "LIGHT2_OFF");
        enqueueIfNotPending(gw, dev, blinkOn ? "LIGHT3_ON" : "LIGHT3_OFF");
        enqueueIfNotPending(gw, dev, blinkOn ? "LIGHT4_ON" : "LIGHT4_OFF");
    }

    private void enqueueIfNotPending(String gw, String dev, String cmd) {
        if (commandRepo.existsByGatewayIdAndDeviceIdAndCmdAndStatus(
                gw, dev, cmd, DeviceCommandEntity.Status.PENDING)) {
            return;
        }

        commandRepo.save(DeviceCommandEntity.builder()
                .gatewayId(gw)
                .deviceId(dev)
                .cmd(cmd)
                .payload(cmd)
                .status(DeviceCommandEntity.Status.PENDING)
                .createdAt(Instant.now())
                .build());
    }
}
