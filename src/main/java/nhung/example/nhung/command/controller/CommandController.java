package nhung.example.nhung.command.controller;

import nhung.example.nhung.command.CommandResponse;
import nhung.example.nhung.command.CreateCommandRequest;
import nhung.example.nhung.command.service.DeviceCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commands")
public class CommandController {

    private final DeviceCommandService svc;

    public CommandController(DeviceCommandService svc) {
        this.svc = svc;
    }

    @PostMapping
    public ResponseEntity<CommandResponse> create(@RequestBody CreateCommandRequest req) {
        return ResponseEntity.ok(svc.createCommand(req));
    }
}

