package nhung.example.nhung.config;

public class Endpoints {

    // URL frontend
    public static final String FRONT_END_HOST = "http://160.191.242.100:3000";

    // ============ PUBLIC ============
    public static final String[] PUBLIC_GET_ENDPOINTS = {
            "/api/auth/verify",
            "/api/auth/verify/**",
            "/api/devices/**",
            "/api/activity/**",
            "/api/chat/**",
            "/api/gateway/**",
            "/api/telemetry/**",
            // 🔥 EMERGENCY
            "/api/emergency/**",

    };

    public static final String[] PUBLIC_POST_ENDPOINTS = {
            "/api/auth/register",
            "/api/auth/login",
            "/api/lights/**",
            "/api/door/**",
            "/api/pump/**",
            "/api/fan/**",
            "/api/horn/**",
            "/api/lcd/**",
            "/api/temperature/**",
            "/api/chat/send",
            "/api/commands",
            "/api/telemetry",
            "/api/gateway/*/commands/*/ack",
            "/api/ai/**",
            // 🔥 EMERGENCY
            "/api/emergency/**",
            // ⏰ SCHEDULE
            "/api/schedules",
            "/api/schedules/**",
            "/api/pass/**",
    };

    public static final String[] PUBLIC_PUT_ENDPOINTS = {
            "/api/schedules/**"
    };
    public static final String[] PUBLIC_DELETE_ENDPOINTS = {
            "/api/schedules/**"
    };

    // ============ VIEWER ============
    // xem trạng thái thiết bị
    public static final String[] VIEWER_GET_ENDPOINTS = {
            "/api/devices/**",
            "/api/activity/**",
            "/api/chat/**"
    };
    public static final String[] VIEWER_POST_ENDPOINTS = {};
    public static final String[] VIEWER_PUT_ENDPOINTS = {};
    public static final String[] VIEWER_DELETE_ENDPOINTS = {};

    // ============ OPERATOR ============
    // điều khiển thiết bị
    public static final String[] OPERATOR_POST_ENDPOINTS = {
            "/api/lights/**",
            "/api/door/**",
            "/api/pump/**",
            "/api/fan/**",
            "/api/horn/**",
            "/api/lcd/**",
            "/api/temperature/**",
            "/api/chat/send"
    };
    public static final String[] OPERATOR_PUT_ENDPOINTS = {
            "/api/lights/**",
            "/api/door/**",
            "/api/pump/**",
            "/api/fan/**",
            "/api/horn/**",
            "/api/lcd/**"
    };
    public static final String[] OPERATOR_DELETE_ENDPOINTS = {};

    // ============ ADMIN ============
    // quản lý user/role
    public static final String[] ADMIN_GET_ENDPOINTS = {
            "/api/admin/**",
            "/api/admin/activity/**"
    };
    public static final String[] ADMIN_POST_ENDPOINTS = {
            "/api/admin/**"
    };
    public static final String[] ADMIN_PUT_ENDPOINTS = {
            "/api/admin/**"
    };
    public static final String[] ADMIN_DELETE_ENDPOINTS = {
            "/api/admin/**"
    };
}

