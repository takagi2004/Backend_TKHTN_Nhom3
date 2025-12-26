package nhung.example.nhung.command.controller;

import nhung.example.nhung.command.TelemetryRequest;
import nhung.example.nhung.command.service.DeviceCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    private final DeviceCommandService svc;

    public TelemetryController(DeviceCommandService svc) {
        this.svc = svc;
    }

    @PostMapping
    public ResponseEntity<?> ingest(@RequestBody TelemetryRequest req) {
        svc.ingestTelemetry(req);
        return ResponseEntity.ok().build();
    }
}

