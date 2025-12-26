package nhung.example.nhung.command.controller;
import nhung.example.nhung.command.AckRequest;
import nhung.example.nhung.command.CommandResponse;
import nhung.example.nhung.command.service.DeviceCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gateway/{gatewayId}")
public class GatewayController {

    private final DeviceCommandService svc;

    public GatewayController(DeviceCommandService svc) {
        this.svc = svc;
    }

    @GetMapping("/commands/next")
    public ResponseEntity<CommandResponse> next(@PathVariable String gatewayId) {
        return svc.getNextPending(gatewayId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/commands/{cmdId}/ack")
    public ResponseEntity<?> ack(@PathVariable String gatewayId,
                                 @PathVariable Long cmdId,
                                 @RequestBody AckRequest req) {
        svc.ack(gatewayId, cmdId, req);
        return ResponseEntity.ok().build();
    }
}

