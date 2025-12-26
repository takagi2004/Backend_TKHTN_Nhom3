package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.*;
import nhung.example.nhung.enity.*;
import nhung.example.nhung.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class AdminUserService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final UserRoleRepository userRoleRepo;
    private final ActivityLogRepository activityRepo;
    private final BCryptPasswordEncoder encoder;
    private final UserSessionRepository sessionRepo;

    public AdminUserService(UserRepository userRepo,
                            RoleRepository roleRepo,
                            UserRoleRepository userRoleRepo,
                            ActivityLogRepository activityRepo,
                            BCryptPasswordEncoder encoder,
                            UserSessionRepository sessionRepo) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.userRoleRepo = userRoleRepo;
        this.activityRepo = activityRepo;
        this.encoder = encoder;
        this.sessionRepo = sessionRepo;
    }

    private UserEntity currentActorOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;

        String username = auth.getName();
        if (username == null || username.isBlank()) return null;

        // cần có method findByUsername trong UserRepository
        return userRepo.findByUsername(username).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<UserEntity> listUsers(String q) {
        if (q == null || q.isBlank()) return userRepo.findAll();
        return userRepo.search(q);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getUser(Long id) {
        UserEntity u = userRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<String> roles = userRoleRepo.findRoleNamesByUsername(u.getUsername());
        return Map.of("user", u, "roles", roles);
    }

    @Transactional
    public Map<String, Object> createUser(AdminCreateUserRequest req) {
        if (req.getUsername() == null || req.getUsername().isBlank())
            throw new IllegalArgumentException("username is required");
        if (req.getPassword() == null || req.getPassword().isBlank())
            throw new IllegalArgumentException("password is required");

        if (req.getEmail() != null && !req.getEmail().isBlank()) {
            if (userRepo.existsByEmail(req.getEmail())) throw new IllegalArgumentException("Email đã tồn tại");
        }
        if (userRepo.existsByUsername(req.getUsername())) throw new IllegalArgumentException("Username đã tồn tại");

        UserEntity saved = userRepo.save(UserEntity.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .passwordHash(encoder.encode(req.getPassword()))
                .enabled(req.isEnabled())
                .fullName(req.getFullName())
                .build());

        setRolesInternal(saved, req.getRoles());

        logAdminUserAction(ActivityLogEntity.ActionType.ADMIN_CREATE_USER, saved.getId(),
                "ADMIN created user=" + saved.getUsername());

        return getUser(saved.getId());
    }

    @Transactional
    public Map<String, Object> updateUser(Long id, AdminUpdateUserRequest req) {
        UserEntity u = userRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (req.getEmail() != null) u.setEmail(req.getEmail());
        if (req.getFullName() != null) u.setFullName(req.getFullName());
        if (req.getEnabled() != null) u.setEnabled(req.getEnabled());

        userRepo.save(u);

        logAdminUserAction(ActivityLogEntity.ActionType.ADMIN_UPDATE_USER, u.getId(),
                "ADMIN updated user=" + u.getUsername());

        return getUser(id);
    }

    @Transactional
    public void resetPassword(Long id, AdminResetPasswordRequest req) {
        if (req.getNewPassword() == null || req.getNewPassword().isBlank())
            throw new IllegalArgumentException("newPassword is required");

        UserEntity u = userRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setPasswordHash(encoder.encode(req.getNewPassword()));
        userRepo.save(u);

        logAdminUserAction(ActivityLogEntity.ActionType.ADMIN_RESET_PASSWORD, u.getId(),
                "ADMIN reset password user=" + u.getUsername());
    }

    @Transactional
    public Map<String, Object> setRoles(Long id, AdminSetRolesRequest req) {
        UserEntity u = userRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        setRolesInternal(u, req.getRoles());

        logAdminUserAction(ActivityLogEntity.ActionType.ADMIN_SET_ROLES, u.getId(),
                "ADMIN set roles user=" + u.getUsername() + " roles=" + req.getRoles());

        return getUser(id);
    }

    @Transactional
    public Map<String, Object> setEnabled(Long id, AdminSetEnabledRequest req) {
        if (req.getEnabled() == null) throw new IllegalArgumentException("enabled is required");

        UserEntity u = userRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setEnabled(req.getEnabled());
        userRepo.save(u);

        logAdminUserAction(ActivityLogEntity.ActionType.ADMIN_SET_ENABLED, u.getId(),
                "ADMIN set enabled user=" + u.getUsername() + " enabled=" + req.getEnabled());

        return getUser(id);
    }

    @Transactional
    public void deleteUser(Long id) {
        UserEntity u = userRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));

        // ✅ gỡ FK log->user trước
        activityRepo.detachUser(id);

        // xóa session/roles/user
        sessionRepo.deleteByUserId(id);
        userRoleRepo.deleteByUserId(id);
        userRepo.delete(u);

        // ✅ log vẫn ghi được vì targetId là Long
        logAdminUserAction(ActivityLogEntity.ActionType.ADMIN_DELETE_USER, id,
                "ADMIN deleted user=" + u.getUsername());
    }

    private void setRolesInternal(UserEntity u, List<String> roles) {
        List<String> r = (roles == null || roles.isEmpty()) ? List.of("VIEWER") : roles;

        userRoleRepo.deleteByUserId(u.getId());

        for (String roleName : r) {
            if (roleName == null || roleName.isBlank()) continue;

            RoleEntity role = roleRepo.findByName(roleName.toUpperCase())
                    .orElseThrow(() -> new IllegalStateException("Role not found: " + roleName));

            userRoleRepo.save(UserRoleEntity.builder()
                    .user(u)
                    .role(role)
                    .build());
        }
    }

    private void logAdminUserAction(ActivityLogEntity.ActionType action, Long targetUserId, String detail) {
        UserEntity actor = currentActorOrNull(); // ✅ đúng tên hàm bạn đã viết

        activityRepo.save(ActivityLogEntity.builder()
                .user(actor) // ai làm (có thì set)
                .actionType(action)
                .targetType(ActivityLogEntity.TargetType.USER)
                .targetId(targetUserId) // ✅ targetId là Long
                .detail(detail)
                .createdAt(Instant.now())
                .build());
    }


}
