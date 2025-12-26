package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.DeviceStatusResponse;
import nhung.example.nhung.admin.dto.OnlineUsersResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService svc;

    public AdminDashboardController(AdminDashboardService svc) {
        this.svc = svc;
    }

    // GET /api/admin/dashboard/status?gatewayId=gw-1
    @GetMapping("/status")
    public ResponseEntity<DeviceStatusResponse> deviceStatus(@RequestParam(required = false) String gatewayId) {
        return ResponseEntity.ok(svc.deviceStatus(gatewayId));
    }

    // GET /api/admin/dashboard/online?windowSeconds=120
    @GetMapping("/online")
    public ResponseEntity<OnlineUsersResponse> online(@RequestParam(defaultValue = "120") long windowSeconds) {
        return ResponseEntity.ok(svc.onlineUsers(windowSeconds));
    }
}
