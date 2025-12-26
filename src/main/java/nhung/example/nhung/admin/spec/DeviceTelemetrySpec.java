package nhung.example.nhung.admin.spec;

import nhung.example.nhung.enity.DeviceTelemetryEntity;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public class DeviceTelemetrySpec {

    public static Specification<DeviceTelemetryEntity> gatewayId(String gw) {
        return (root, q, cb) -> (gw == null || gw.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("gatewayId"), gw);
    }

    public static Specification<DeviceTelemetryEntity> deviceId(String dev) {
        return (root, q, cb) -> (dev == null || dev.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("deviceId"), dev);
    }

    public static Specification<DeviceTelemetryEntity> from(Instant from) {
        return (root, q, cb) -> (from == null)
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<DeviceTelemetryEntity> to(Instant to) {
        return (root, q, cb) -> (to == null)
                ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }

    public static Specification<DeviceTelemetryEntity> keyword(String kw) {
        return (root, q, cb) -> (kw == null || kw.isBlank())
                ? cb.conjunction()
                : cb.like(cb.lower(root.get("rawLine")), "%" + kw.toLowerCase() + "%");
    }
}

