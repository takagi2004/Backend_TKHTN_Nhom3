package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.AdminSendMailRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/mail")
public class AdminMailController {

    private final AdminMailService svc;

    public AdminMailController(AdminMailService svc) {
        this.svc = svc;
    }

    // POST /api/admin/mail/send
    @PostMapping("/send")
    public ResponseEntity<?> send(@RequestBody AdminSendMailRequest req) {
        return ResponseEntity.ok(svc.send(req));
    }
}
