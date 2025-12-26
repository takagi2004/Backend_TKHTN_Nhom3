package nhung.example.nhung.timer;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
public class DeviceScheduleController {

    private final DeviceScheduleService service;

    public DeviceScheduleController(DeviceScheduleService service) {
        this.service = service;
    }

    // ADD
    @PostMapping
    public ResponseEntity<ScheduleResponse> create(@RequestBody ScheduleCreateRequest req) {
        return ResponseEntity.ok(service.create(req));
    }

    // EDIT
    @PutMapping("/{id}")
    public ResponseEntity<ScheduleResponse> update(@PathVariable Long id, @RequestBody ScheduleCreateRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    // PAUSE
    @PostMapping("/{id}/pause")
    public ResponseEntity<?> pause(@PathVariable Long id) {
        service.pause(id);
        return ResponseEntity.ok().build();
    }

    // RESUME
    @PostMapping("/{id}/resume")
    public ResponseEntity<?> resume(@PathVariable Long id) {
        service.resume(id);
        return ResponseEntity.ok().build();
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    // LIST (filter optional)
    // GET /api/schedules
    // GET /api/schedules?gatewayId=gw-1
    // GET /api/schedules?gatewayId=gw-1&deviceId=arduino-2
    @GetMapping
    public ResponseEntity<List<ScheduleResponse>> list(
            @RequestParam(required = false) String gatewayId,
            @RequestParam(required = false) String deviceId
    ) {
        return ResponseEntity.ok(service.list(gatewayId, deviceId));
    }
    @PostMapping("/batch")
    public ResponseEntity<List<ScheduleResponse>> batch(@RequestBody ScheduleBatchRequest req) {
        return ResponseEntity.ok(service.createBatch(req));
    }
}
