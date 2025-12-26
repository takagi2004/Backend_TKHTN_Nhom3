package nhung.example.nhung.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/admin/telemetry")
public class AdminTelemetryController {

    private final AdminTelemetryService svc;

    public AdminTelemetryController(AdminTelemetryService svc) {
        this.svc = svc;
    }

    // GET /api/admin/telemetry?gatewayId=gw-1&deviceId=arduino-2&q=L1&page=0&size=50&from=...&to=...
    @GetMapping
    public ResponseEntity<?> search(
            @RequestParam(required = false) String gatewayId,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long from,
            @RequestParam(required = false) Long to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        Instant fromI = (from == null) ? null : Instant.ofEpochMilli(from);
        Instant toI = (to == null) ? null : Instant.ofEpochMilli(to);
        return ResponseEntity.ok(svc.search(gatewayId, deviceId, q, fromI, toI, page, size));
    }

    // DELETE /api/admin/telemetry?gatewayId=gw-1
    @DeleteMapping
    public ResponseEntity<?> deleteByGateway(@RequestParam String gatewayId) {
        long deleted = svc.deleteByGateway(gatewayId);
        return ResponseEntity.ok(java.util.Map.of("deleted", deleted));
    }
}

