package nhung.example.nhung.command.controller;

import nhung.example.nhung.enity.DeviceTelemetryEntity;
import nhung.example.nhung.repository.DeviceTelemetryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryQueryController {

    private final DeviceTelemetryRepository telemetryRepo;

    public TelemetryQueryController(DeviceTelemetryRepository telemetryRepo) {
        this.telemetryRepo = telemetryRepo;
    }

    // GET: /api/telemetry/latest?gatewayId=gw-1&deviceId=arduino-2
    @GetMapping("/latest")
    public ResponseEntity<List<DeviceTelemetryEntity>> latest(
            @RequestParam String gatewayId,
            @RequestParam(required = false) String deviceId
    ) {
        List<DeviceTelemetryEntity> rows;

        if (deviceId == null || deviceId.isBlank()) {
            rows = telemetryRepo.findTop50ByGatewayIdOrderByCreatedAtDesc(gatewayId);
        } else {
            rows = telemetryRepo.findTop50ByGatewayIdAndDeviceIdOrderByCreatedAtDesc(gatewayId, deviceId);
        }

        return ResponseEntity.ok(rows);
    }
}

