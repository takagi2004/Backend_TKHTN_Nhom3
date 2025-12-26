package nhung.example.nhung.admin.spec;

import nhung.example.nhung.enity.DeviceCommandEntity;
import org.springframework.data.jpa.domain.Specification;

public class DeviceCommandSpec {

    public static Specification<DeviceCommandEntity> gatewayId(String gw) {
        return (root, q, cb) -> (gw == null || gw.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("gatewayId"), gw);
    }

    public static Specification<DeviceCommandEntity> deviceId(String dev) {
        return (root, q, cb) -> (dev == null || dev.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("deviceId"), dev);
    }

    public static Specification<DeviceCommandEntity> status(String st) {
        return (root, q, cb) -> (st == null || st.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("status"), DeviceCommandEntity.Status.valueOf(st));
    }

    public static Specification<DeviceCommandEntity> cmd(String cmd) {
        return (root, q, cb) -> (cmd == null || cmd.isBlank())
                ? cb.conjunction()
                : cb.like(cb.upper(root.get("cmd")), "%" + cmd.toUpperCase() + "%");
    }
}

