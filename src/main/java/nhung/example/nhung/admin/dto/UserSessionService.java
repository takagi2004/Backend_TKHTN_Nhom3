package nhung.example.nhung.admin.dto;

import nhung.example.nhung.enity.UserEntity;
import nhung.example.nhung.enity.UserSessionEntity;
import nhung.example.nhung.repository.UserSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;


@Service
public class UserSessionService {

    private final UserSessionRepository repo;

    public UserSessionService(UserSessionRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void touch(UserEntity user, String ip, String userAgent) {
        if (user == null) return;

        UserSessionEntity s = repo.findTop1ByUserIdOrderByLastSeenAtDesc(user.getId())
                .orElse(UserSessionEntity.builder()
                        .userId(user.getId())
                        .username(user.getUsername())
                        .createdAt(Instant.now())
                        .build());

        s.setUsername(user.getUsername());
        s.setIp(ip);
        s.setUserAgent(userAgent);
        s.setLastSeenAt(Instant.now());

        repo.save(s);
    }
}
