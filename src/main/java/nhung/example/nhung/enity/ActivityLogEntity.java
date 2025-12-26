package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "activity_logs", indexes = {
        @Index(name = "idx_act_time", columnList = "created_at"),
        @Index(name = "idx_act_user_time", columnList = "user_id, created_at"),
        @Index(name = "idx_act_target", columnList = "target_type, target_index, created_at"),
        @Index(name = "idx_act_target_id_time", columnList = "target_type, target_id, created_at"),
        @Index(name = "idx_act_gw_time", columnList = "gateway_id, created_at"),
        @Index(name = "idx_act_gw_dev_time", columnList = "gateway_id, device_id, created_at")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ActivityLogEntity {

    public enum ActionType {
        LOGIN, LOGOUT, CHANGE_PASSWORD,
        LIGHT_ON, LIGHT_OFF, LIGHT_BRIGHTNESS,
        DOOR_OPEN, DOOR_CLOSE, DOOR_LOCK, DOOR_UNLOCK,
        PUMP_ON, PUMP_OFF, PUMP_SPEED,
        FAN_ON, FAN_OFF, FAN_LEVEL,
        HORN_ON, HORN_OFF,
        LCD_SET_TEXT, LCD_BACKLIGHT,
        TEMPERATURE_UPDATE,
        CHAT_MESSAGE,

        // ✅ ADMIN USER
        ADMIN_CREATE_USER,
        ADMIN_UPDATE_USER,
        ADMIN_DELETE_USER,
        ADMIN_SET_ENABLED,
        ADMIN_RESET_PASSWORD,
        ADMIN_SET_ROLES
    }

    public enum TargetType {
        LIGHT, DOOR, PUMP, FAN, HORN, LCD, TEMPERATURE, USER, CHAT, SYSTEM
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ actor: ai thực hiện (ADMIN). Nếu chưa lấy được actor có thể null.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(name = "gateway_id", length = 64)
    private String gatewayId;

    @Column(name = "device_id", length = 64)
    private String deviceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 40)
    private ActionType actionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 20)
    private TargetType targetType;

    @Column(name = "target_index")
    private Integer targetIndex;

    // ✅ targetId = userId bị tác động (hoặc device id,...)
    @Column(name = "target_id")
    private Long targetId;

    @Column(columnDefinition = "TEXT")
    private String detail;

    @Column(name = "before_value", columnDefinition = "TEXT")
    private String beforeValue;

    @Column(name = "after_value", columnDefinition = "TEXT")
    private String afterValue;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }
}
