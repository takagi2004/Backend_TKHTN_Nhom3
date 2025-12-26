package nhung.example.nhung.pass;

import nhung.example.nhung.command.CommandResponse;
import nhung.example.nhung.command.service.DeviceCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pass")
public class PassController {

    private final DeviceCommandService svc;

    public PassController(DeviceCommandService svc) {
        this.svc = svc;
    }

    @PostMapping("/change")
    public ResponseEntity<CommandResponse> change(@RequestBody ChangePassRequest req) {
        return ResponseEntity.ok(svc.changePass(req));
    }
}
