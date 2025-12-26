package nhung.example.nhung.admin.dto;

import lombok.*;
import nhung.example.nhung.enity.ActivityLogEntity;

import java.time.Instant;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ActivityLogDto {
    private Long id;

    // actor
    private Long userId;
    private String username;
    private String fullName;

    private String gatewayId;
    private String deviceId;

    private ActivityLogEntity.ActionType actionType;
    private ActivityLogEntity.TargetType targetType;
    private Integer targetIndex;
    private Long targetId;

    private String detail;
    private String beforeValue;
    private String afterValue;

    private String ipAddress;
    private Instant createdAt;
}
