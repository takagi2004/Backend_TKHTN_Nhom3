package nhung.example.nhung.chatbot.lcd;

import nhung.example.nhung.command.CreateCommandRequest;
import nhung.example.nhung.command.service.DeviceCommandService;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LcdScrollService {

    private final DeviceCommandService commandService;

    public LcdScrollService(DeviceCommandService commandService) {
        this.commandService = commandService;
    }

    // Mỗi gateway giữ 1 job scroll (LCD arduino-1)
    private final ConcurrentHashMap<String, ScrollJob> jobs = new ConcurrentHashMap<>();

    private static class ScrollJob {
        String gw;
        String deviceId;

        int mode; // 1: line1, 2: line2, 3: both
        String textAscii; // text đã bỏ dấu, giữ '|' nếu user muốn tách dòng

        // window sizes
        int winLen; // 16 hoặc 32
        int pos;    // vị trí scroll (0..max)

        long nextAtMs;
        int delayMs = 650;  // tốc độ chạy
        int holdMs  = 1200; // đứng yên lúc bắt đầu
        boolean firstFrame = true;

        long version; // để ngăn job cũ chạy
    }

    public boolean isActive(String gw) {
        return jobs.containsKey(gw);
    }

    public void stop(String gw) {
        jobs.remove(gw);
    }

    /**
     * Start scroll hoặc show static.
     * - mode 1/2: dùng window 16
     * - mode 3: dùng window 32 (2 dòng)
     *
     * textRaw: có dấu (user nhập) -> service sẽ convert sang ASCII không dấu để gửi C#
     */
    public void set(String gw, String deviceId, int mode, String textRaw) {
        String ascii = toAsciiNoVn(textRaw);

        ScrollJob job = new ScrollJob();
        job.gw = gw;
        job.deviceId = deviceId;
        job.mode = mode;
        job.textAscii = ascii;
        job.winLen = (mode == 3) ? 32 : 16;
        job.pos = 0;
        job.firstFrame = true;
        job.nextAtMs = 0;
        job.version = System.nanoTime(); // unique

        // nếu không cần scroll (<= winLen) -> gửi 1 lần rồi KHÔNG giữ job
        if (effectiveLen(ascii) <= job.winLen) {
            pushFrame(gw, deviceId, mode, ascii, 0);
            jobs.remove(gw);
            return;
        }

        jobs.put(gw, job);
        // gửi frame đầu ngay
        pushFrame(gw, deviceId, mode, ascii, 0);
    }

    /**
     * Tick chạy nền: scroll liên tục cho tới khi có set() mới (job bị replace) hoặc stop().
     */
    public void tick() {
        long now = System.currentTimeMillis();

        for (var e : jobs.entrySet()) {
            ScrollJob j = e.getValue();
            if (j == null) {
                jobs.remove(e.getKey());
                continue;
            }

            if (now < j.nextAtMs) continue;

            int maxPos = Math.max(0, effectiveLen(j.textAscii) - j.winLen);

            if (j.firstFrame) {
                j.firstFrame = false;
                j.nextAtMs = now + j.holdMs;
                continue;
            }

            j.pos++;
            if (j.pos > maxPos) {
                // quay vòng lại từ đầu (liên tục)
                j.pos = 0;
                j.nextAtMs = now + j.holdMs;
            } else {
                j.nextAtMs = now + j.delayMs;
            }

            pushFrame(j.gw, j.deviceId, j.mode, j.textAscii, j.pos);
        }
    }

    // ===== core: push frame =====

    private void pushFrame(String gw, String deviceId, int mode, String ascii, int pos) {
        if (mode == 1) {
            String l1 = window(ascii, pos, 16);
            enqueue(gw, deviceId, "LCD1", "1:" + l1);
            return;
        }
        if (mode == 2) {
            String l2 = window(ascii, pos, 16);
            enqueue(gw, deviceId, "LCD2", "2:" + l2);
            return;
        }

        // mode == 3: both lines 32 chars
        // Nếu user có '|' thì coi như họ muốn tách 2 dòng tĩnh/scroll theo 2 dòng ghép.
        String w32 = window32(ascii, pos); // luôn 32
        String l1 = w32.substring(0, 16);
        String l2 = w32.substring(16, 32);

        enqueue(gw, deviceId, "LCD1", "1:" + l1);
        enqueue(gw, deviceId, "LCD2", "2:" + l2);
    }

    private void enqueue(String gw, String deviceId, String cmd, String payload) {
        commandService.createCommand(CreateCommandRequest.builder()
                .gatewayId(gw)
                .deviceId(deviceId)
                .cmd(cmd)
                .payload(payload)
                .build());
    }

    // ===== window helpers (SHIFT theo từng ký tự => không đứt câu kiểu bạn muốn) =====

    private static String window(String s, int pos, int winLen) {
        String x = normalizeSpaces(s);
        if (x.length() <= winLen) return padRight(x, winLen);

        int start = clamp(pos, 0, x.length() - winLen);
        return x.substring(start, start + winLen);
    }

    private static String window32(String ascii, int pos) {
        // nếu có '|' thì nối thành 1 stream 32 cho LCD: thay '|' thành khoảng trắng (đỡ lỗi hiển thị)
        String x = normalizeSpaces(ascii).replace('|', ' ');
        if (x.length() <= 32) return padRight(x, 32);

        int start = clamp(pos, 0, x.length() - 32);
        return x.substring(start, start + 32);
    }

    private static int effectiveLen(String s) {
        if (s == null) return 0;
        // coi '|' như ký tự bình thường (nhưng window32 sẽ đổi sang space)
        return normalizeSpaces(s).length();
    }

    private static String normalizeSpaces(String s) {
        if (s == null) return "";
        String x = s.replace("\r", "").replace("\n", " ").trim();
        x = x.replaceAll("\\s+", " ");
        return x;
    }

    private static String padRight(String s, int n) {
        if (s == null) s = "";
        if (s.length() >= n) return s.substring(0, n);
        return s + " ".repeat(n - s.length());
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(v, hi));
    }

    // ===== ASCII no-VN: chỉ payload gửi xuống C# =====
    public static String toAsciiNoVn(String s) {
        if (s == null) return "";
        String x = s.trim().replace("\r", "").replace("\n", " ");
        x = x.replace("đ", "d").replace("Đ", "D");
        x = Normalizer.normalize(x, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        // giữ ASCII cơ bản + '|' để tách dòng
        x = x.replaceAll("[^\\x20-\\x7E|]", " ");
        x = x.replaceAll("\\s+", " ").trim();
        return x;
    }
}

