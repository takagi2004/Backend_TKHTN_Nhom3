package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService svc;

    public AdminUserController(AdminUserService svc) {
        this.svc = svc;
    }

    @GetMapping
    public ResponseEntity<?> list(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(svc.listUsers(q));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detail(@PathVariable Long id) {
        return ResponseEntity.ok(svc.getUser(id));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody AdminCreateUserRequest req) {
        return ResponseEntity.ok(svc.createUser(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody AdminUpdateUserRequest req) {
        return ResponseEntity.ok(svc.updateUser(id, req));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<?> resetPassword(@PathVariable Long id, @RequestBody AdminResetPasswordRequest req) {
        svc.resetPassword(id, req);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/roles")
    public ResponseEntity<?> setRoles(@PathVariable Long id, @RequestBody AdminSetRolesRequest req) {
        return ResponseEntity.ok(svc.setRoles(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        svc.deleteUser(id);
        return ResponseEntity.ok().build();
    }
    @PutMapping("/{id}/enabled")
    public ResponseEntity<?> setEnabled(@PathVariable Long id, @RequestBody AdminSetEnabledRequest req) {
        return ResponseEntity.ok(svc.setEnabled(id, req));
    }

}

