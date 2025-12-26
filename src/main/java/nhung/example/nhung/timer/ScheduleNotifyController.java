package nhung.example.nhung.timer;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/notify")
public class ScheduleNotifyController {

    private final ScheduleNotifyHub hub;

    public ScheduleNotifyController(ScheduleNotifyHub hub) {
        this.hub = hub;
    }

    // FE mở stream: /api/notify/subscribe?gatewayId=...&deviceId=...
    @GetMapping("/subscribe")
    public SseEmitter subscribe(
            @RequestParam String gatewayId,
            @RequestParam String deviceId
    ) {
        return hub.subscribe(gatewayId, deviceId);
    }
}

