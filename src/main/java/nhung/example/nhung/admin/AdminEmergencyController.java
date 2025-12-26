package nhung.example.nhung.admin;

import nhung.example.nhung.command.warning.EmergencyRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/emergency")
public class AdminEmergencyController {

    private final AdminEmergencyService svc;

    public AdminEmergencyController(AdminEmergencyService svc) {
        this.svc = svc;
    }

    @GetMapping("/state")
    public ResponseEntity<?> state() {
        return ResponseEntity.ok(svc.state());
    }

    @PostMapping("/{gatewayId}")
    public ResponseEntity<?> trigger(@PathVariable String gatewayId,
                                     @RequestBody EmergencyRequest req) {
        svc.trigger(gatewayId, req);
        return ResponseEntity.ok().build();
    }
}

