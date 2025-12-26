package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.AdminSendMailRequest;
import nhung.example.nhung.enity.ActivityLogEntity;
import nhung.example.nhung.login_register.register.MailService;
import nhung.example.nhung.repository.ActivityLogRepository;
import nhung.example.nhung.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class AdminMailService {

    private final UserRepository userRepo;
    private final MailService mailService;
    private final ActivityLogRepository activityRepo;

    public AdminMailService(UserRepository userRepo, MailService mailService, ActivityLogRepository activityRepo) {
        this.userRepo = userRepo;
        this.mailService = mailService;
        this.activityRepo = activityRepo;
    }

    @Transactional
    public Map<String, Object> send(AdminSendMailRequest req) {
        if (req.getSubject() == null || req.getSubject().isBlank())
            throw new IllegalArgumentException("subject is required");
        if (req.getContent() == null || req.getContent().isBlank())
            throw new IllegalArgumentException("content is required");

        Set<String> targets = new LinkedHashSet<>();

        // 1) userIds -> email
        if (req.getUserIds() != null && !req.getUserIds().isEmpty()) {
            req.getUserIds().forEach(id -> userRepo.findById(id).ifPresent(u -> {
                if (u.getEmail() != null && !u.getEmail().isBlank())
                    targets.add(u.getEmail().trim());
            }));
        }

        // 2) emails truyền thẳng
        if (req.getEmails() != null && !req.getEmails().isEmpty()) {
            req.getEmails().stream()
                    .filter(e -> e != null && !e.isBlank())
                    .map(String::trim)
                    .forEach(targets::add);
        }

        // 3) nếu rỗng -> ALL
        if (targets.isEmpty()) {
            userRepo.findAllEmails().stream()
                    .filter(e -> e != null && !e.isBlank())
                    .map(String::trim)
                    .forEach(targets::add);
        }

        List<String> to = new ArrayList<>(targets);
        mailService.send(req.getSubject(), req.getContent(), req.isHtml(), to);

        // log hoạt động gửi mail
        activityRepo.save(ActivityLogEntity.builder()
                .actionType(ActivityLogEntity.ActionType.CHAT_MESSAGE) // muốn đẹp: thêm MAIL_SENT vào enum
                .targetType(ActivityLogEntity.TargetType.SYSTEM)
                .detail("ADMIN sent mail subject=" + req.getSubject() + " to=" + to.size())
                .createdAt(Instant.now())
                .build());

        return Map.of("sent", to.size(), "emails", to);
    }
}
