package nhung.example.nhung.admin.spec;

import nhung.example.nhung.enity.ActivityLogEntity;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.JoinType;
import java.time.Instant;

public class ActivityLogSpec {

    public static Specification<ActivityLogEntity> gatewayId(String gatewayId) {
        return (root, query, cb) -> {
            if (gatewayId == null || gatewayId.isBlank()) return cb.conjunction();
            return cb.equal(root.get("gatewayId"), gatewayId);
        };
    }

    public static Specification<ActivityLogEntity> actorUserId(Long actorUserId) {
        return (root, query, cb) -> {
            if (actorUserId == null) return cb.conjunction();
            return cb.equal(root.get("user").get("id"), actorUserId);
        };
    }


    public static Specification<ActivityLogEntity> actionType(String actionType) {
        return (root, query, cb) -> {
            if (actionType == null || actionType.isBlank()) return cb.conjunction();
            return cb.equal(root.get("actionType"), ActivityLogEntity.ActionType.valueOf(actionType));
        };
    }

    public static Specification<ActivityLogEntity> keyword(String q) {
        return (root, query, cb) -> {
            if (q == null || q.isBlank()) return cb.conjunction();
            String like = "%" + q.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("detail")), like),
                    cb.like(cb.lower(root.get("beforeValue")), like),
                    cb.like(cb.lower(root.get("afterValue")), like),
                    cb.like(cb.lower(root.get("ipAddress")), like),
                    cb.like(cb.lower(root.get("deviceId")), like),
                    cb.like(cb.lower(root.get("gatewayId")), like)
            );
        };
    }

    // ✅ NEW: lọc theo user thực hiện (actor)

    public static Specification<ActivityLogEntity> from(Instant from) {
        return (root, query, cb) -> from == null ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<ActivityLogEntity> to(Instant to) {
        return (root, query, cb) -> to == null ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }
    public static Specification<ActivityLogEntity> targetUserId(Long userId) {
        if (userId == null) return null;
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("user").get("id"), userId),
                cb.and(
                        cb.equal(root.get("targetType"), ActivityLogEntity.TargetType.USER),
                        cb.equal(root.get("targetId"), userId)
                )
        );
    }


}
