package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.AdminEnqueueCommandRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/commands")
public class AdminCommandController {

    private final AdminCommandService svc;

    public AdminCommandController(AdminCommandService svc) {
        this.svc = svc;
    }

    // GET /api/admin/commands?gatewayId=gw-1&deviceId=arduino-2&status=PENDING&cmd=LIGHT&page=0&size=50
    @GetMapping
    public ResponseEntity<?> search(
            @RequestParam(required = false) String gatewayId,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String cmd,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        return ResponseEntity.ok(svc.search(gatewayId, deviceId, status, cmd, page, size));
    }

    // POST /api/admin/commands/enqueue
    @PostMapping("/enqueue")
    public ResponseEntity<?> enqueue(@RequestBody AdminEnqueueCommandRequest req) {
        return ResponseEntity.ok(svc.enqueue(req));
    }

    // DELETE /api/admin/commands/pending?gatewayId=gw-1&deviceId=arduino-2
    @DeleteMapping("/pending")
    public ResponseEntity<?> deleteAllPending(
            @RequestParam String gatewayId,
            @RequestParam String deviceId
    ) {
        int n = svc.deleteAllPending(gatewayId, deviceId);
        return ResponseEntity.ok(java.util.Map.of("deleted", n));
    }
}

