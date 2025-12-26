package nhung.example.nhung.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/admin/activity")
public class AdminActivityController {

    private final AdminActivityService svc;

    public AdminActivityController(AdminActivityService svc) {
        this.svc = svc;
    }

    @GetMapping
    public ResponseEntity<?> search(
            @RequestParam(required = false) String gatewayId,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String q,

            // ✅ NEW: rõ nghĩa
            @RequestParam(required = false) Long actorUserId,
            @RequestParam(required = false) Long targetUserId,

            // ✅ backward compatible (nếu FE cũ vẫn gửi userId)
            @RequestParam(required = false) Long userId,

            @RequestParam(required = false) Long from,
            @RequestParam(required = false) Long to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        Instant fromI = (from == null) ? null : Instant.ofEpochMilli(from);
        Instant toI   = (to == null) ? null : Instant.ofEpochMilli(to);

        // nếu userId có mà targetUserId chưa có => hiểu là targetUserId (mở user activity)
        if (targetUserId == null && userId != null) targetUserId = userId;

        return ResponseEntity.ok(svc.search(gatewayId, actionType, q, actorUserId, targetUserId, fromI, toI, page, size));
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return ResponseEntity.ok(svc.get(id));
    }

    @GetMapping("/device")
    public ResponseEntity<?> byDevice(@RequestParam String targetType,
                                      @RequestParam(required = false) Integer targetIndex,
                                      @RequestParam(required = false) Long targetId,
                                      @RequestParam(defaultValue = "200") int limit) {
        return ResponseEntity.ok(svc.byDevice(targetType, targetIndex, targetId, limit));
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> byUser(@PathVariable Long userId,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "200") int size) {
        return ResponseEntity.ok(svc.activityOfUser(userId, page, size));
    }

}
