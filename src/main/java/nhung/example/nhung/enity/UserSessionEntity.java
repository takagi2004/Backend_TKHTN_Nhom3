package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter @Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_session",
        indexes = {
                @Index(name = "idx_user_session_user", columnList = "userId"),
                @Index(name = "idx_user_session_lastSeen", columnList = "lastSeenAt")
        })
public class UserSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String username;

    private Instant createdAt;
    private Instant lastSeenAt;

    private String ip;
    private String userAgent;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
        if (lastSeenAt == null) lastSeenAt = Instant.now();
    }
}

