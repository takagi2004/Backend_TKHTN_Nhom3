package nhung.example.nhung.admin.dto;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter @Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnlineUsersResponse {

    private Instant serverTime;
    private long onlineCount;
    private long totalSessionsRecent; // count session trong cửa sổ online window
    private List<OnlineUser> users;

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OnlineUser {
        private Long userId;
        private String username;
        private Instant lastSeenAt;
        private String ip;
        private String userAgent;
    }
}
