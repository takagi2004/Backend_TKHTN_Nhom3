package nhung.example.nhung.chatbot.controler_service;

import nhung.example.nhung.chatbot.ChatAiRequest;
import nhung.example.nhung.chatbot.ChatAiResponse;
import nhung.example.nhung.chatbot.lcd.LcdScrollService;
import nhung.example.nhung.command.CommandResponse;
import nhung.example.nhung.command.CreateCommandRequest;
import nhung.example.nhung.command.service.DeviceCommandService;
import nhung.example.nhung.enity.DeviceTelemetryEntity;
import nhung.example.nhung.repository.DeviceTelemetryRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChatAiService {

    private final DeviceCommandService commandService;
    private final DeviceTelemetryRepository telemetryRepo;
    private final LcdScrollService lcdScroll;

    public ChatAiService(DeviceCommandService commandService,
                         DeviceTelemetryRepository telemetryRepo,
                         LcdScrollService lcdScroll) {
        this.commandService = commandService;
        this.telemetryRepo = telemetryRepo;
        this.lcdScroll = lcdScroll;
    }

    // ====== Memory nhẹ theo gateway ======
    private final ConcurrentHashMap<String, LastContext> memory = new ConcurrentHashMap<>();

    private static class LastContext {
        String lastTarget;   // LIGHT/PUMP/FAN/DOOR/LCD
        Integer lastLightNo; // 1..4
        String lastDeviceId; // arduino-1/2

        boolean lcdLive;     // bật chế độ live LCD?
        int lcdLiveMode;     // 1|2|3(both)
    }

    private LastContext ctxOf(String gw) {
        return memory.computeIfAbsent(gw, k -> {
            LastContext c = new LastContext();
            c.lcdLive = false;
            c.lcdLiveMode = 3;
            return c;
        });
    }

    private void remember(String gw, String target, Integer lightNo, String deviceId) {
        LastContext ctx = ctxOf(gw);
        ctx.lastTarget = target;
        ctx.lastLightNo = lightNo;
        ctx.lastDeviceId = deviceId;
    }

    // ====== Random câu trả lời để “mượt” ======
    private static final Random RND = new Random();
    private String say(String... arr) { return arr[RND.nextInt(arr.length)]; }

    private ChatAiResponse answer(String text) {
        return ChatAiResponse.builder().type("ANSWER").answer(text).build();
    }

    private ChatAiResponse clarify(String text) {
        return ChatAiResponse.builder().type("CLARIFY").answer(text).build();
    }

    private ChatAiResponse unknown() {
        return ChatAiResponse.builder()
                .type("UNKNOWN")
                .answer(say(
                        "Mình chưa hiểu ý bạn. Gợi ý: “bật đèn 1”, “tắt bơm”, “mở cửa”, “nhiệt độ bao nhiêu”, “help”.",
                        "Bạn nói rõ hơn nhé. Ví dụ: “set lcd 1 Xin chào”, “bật chế độ lcd”, “thoát lcd”, hoặc “help”."
                ))
                .build();
    }

    private static final String DEVICE_CTRL_DEFAULT = "arduino-2";
    private static final String DEVICE_LCD_DEFAULT  = "arduino-1";

    // ====== PUBLIC ======
    public ChatAiResponse handle(ChatAiRequest req) {
        String gw = nvl(req.getGatewayId(), "gw-1").trim();
        String msgRaw = nvl(req.getMessage(), "").trim();
        if (msgRaw.isBlank()) return clarify("Bạn muốn mình làm gì nhỉ? Gõ “help” để xem hướng dẫn.");

        LastContext ctx = ctxOf(gw);

        // Trong LIVE LCD: muốn điều khiển thiết bị thì thêm prefix "/"
        boolean forceCommand = msgRaw.startsWith("/");
        String msgForLogic = forceCommand ? msgRaw.substring(1).trim() : msgRaw;
        String m = normalize(msgForLogic);

        // ========== HELP ==========
        if (containsAny(m, "help", "tro giup", "huong dan", "lenh")) {
            return answer(buildHelpText());
        }

        // ========== LIVE LCD OFF ==========
        if (containsAny(m, "thoat lcd", "tat che do lcd", "lcd live off", "lcd auto off")) {
            ctx.lcdLive = false;
            // không bắt buộc stop scroll, nhưng thường user thoát thì nên dừng
            lcdScroll.stop(gw);
            return answer(say(
                    "Ok, mình đã tắt chế độ LIVE LCD.",
                    "Đã thoát chế độ LIVE LCD rồi nhé."
            ));
        }

        // ========== LIVE LCD ON ==========
        if (containsAny(m, "bat che do lcd", "lcd live on", "lcd auto on", "lcd live")) {
            ctx.lcdLive = true;

            if (containsAny(m, " dong 1", " line 1")) ctx.lcdLiveMode = 1;
            else if (containsAny(m, " dong 2", " line 2")) ctx.lcdLiveMode = 2;
            else ctx.lcdLiveMode = 3;

            String modeText = (ctx.lcdLiveMode == 1) ? "dòng 1"
                    : (ctx.lcdLiveMode == 2) ? "dòng 2"
                    : "cả 2 dòng";

            return answer("Ok, đã bật LIVE LCD (" + modeText + "). Giờ bạn nhắn gì mình cũng sẽ hiện lên LCD (nếu dài sẽ tự chạy chữ).\n"
                    + "Muốn tắt thì nhắn: “thoát lcd”.\n"
                    + "Nếu đang LIVE mà bạn vẫn muốn điều khiển thiết bị, thêm dấu “/” ở đầu. Ví dụ: “/bật đèn 1”.");
        }

        // ========== LCD kiểu 1 (set bình thường, linh động) ==========
        LcdIntent lcdIntent = detectLcdIntent(msgForLogic, m);
        if (lcdIntent != null && lcdIntent.text != null) {
            remember(gw, "LCD", null, DEVICE_LCD_DEFAULT);

            // ✅ dùng scroll-service: nếu text dài -> tự chạy liên tục tới khi bị set mới
            lcdScroll.set(gw, DEVICE_LCD_DEFAULT, lcdIntent.mode, lcdIntent.text);

            String modeText = (lcdIntent.mode == 1) ? "dòng 1"
                    : (lcdIntent.mode == 2) ? "dòng 2"
                    : "cả 2 dòng";

            return ChatAiResponse.builder()
                    .type("ANSWER")
                    .answer(say(
                            "Ok, mình đã cập nhật LCD " + modeText + ". Nếu nội dung dài thì mình sẽ cho chạy chữ dần dần.",
                            "Xong rồi. LCD " + modeText + " đã nhận nội dung (dài thì sẽ tự chạy chữ)."
                    ))
                    .build();
        }

        // ========== LIVE LCD: nếu đang bật và KHÔNG forceCommand thì mọi chat -> LCD ==========
        if (ctx.lcdLive && !forceCommand) {
            remember(gw, "LCD", null, DEVICE_LCD_DEFAULT);

            // text hiển thị: user gõ có dấu, payload sẽ tự bỏ dấu trong scroll service
            int mode = ctx.lcdLiveMode;
            lcdScroll.set(gw, DEVICE_LCD_DEFAULT, mode, msgRaw);

            return answer(say(
                    "Ok, mình đã hiện lên LCD (dài thì sẽ tự chạy chữ).",
                    "Đã đẩy lên LCD rồi nhé (nội dung dài sẽ chạy dần dần)."
            ));
        }

        // ========== Chào hỏi ==========
        if (containsAny(m, "xin chao", "chao", "hello", "hi")) {
            return answer(say(
                    "Chào bạn! Bạn muốn mình điều khiển gì: đèn, bơm, quạt, cửa hay LCD? Gõ “help” để xem cách dùng.",
                    "Mình đây. Bạn cần bật/tắt đèn, bơm, quạt, cửa hay set LCD không? Gõ “help” nhé."
            ));
        }

        // ========== Q&A trạng thái ==========
        Optional<DeviceTelemetryEntity> lastTelOpt = telemetryRepo.findTop1ByGatewayIdOrderByCreatedAtDesc(gw);
        TelemetryState st = lastTelOpt.map(t -> parseTelemetryState(t.getRawLine())).orElse(new TelemetryState());

        if (containsAny(m, "nhiet do", "bao nhieu do", "temperature", "nong khong")) {
            if (st.temperatureC == null) return answer("Mình chưa thấy nhiệt độ trong telemetry gần nhất.");
            return answer(say(
                    "Nhiệt độ hiện tại khoảng " + st.temperatureC + "°C.",
                    "Theo dữ liệu gần nhất thì đang " + st.temperatureC + "°C."
            ));
        }

        if (containsAny(m, "trang thai cua", "cua dang", "cua the nao", "cua mo", "cua khoa")) {
            if (st.door == null) return answer("Mình chưa thấy trạng thái cửa trong telemetry gần nhất.");
            return answer(say("Cửa hiện đang " + st.door + ".", "Theo dữ liệu mới nhất: cửa = " + st.door + "."));
        }

        if (containsAny(m, "trang thai bom", "bom dang", "bom the nao")) {
            if (st.pump == null) return answer("Mình chưa thấy trạng thái bơm trong telemetry gần nhất.");
            return answer(say("Bơm nước hiện đang " + st.pump + ".", "Theo dữ liệu mới nhất: bơm = " + st.pump + "."));
        }

        if (containsAny(m, "trang thai quat", "quat dang", "quat the nao")) {
            if (st.fan == null) return answer("Mình chưa thấy trạng thái quạt trong telemetry gần nhất.");
            return answer(say("Quạt hiện đang " + st.fan + ".", "Theo dữ liệu mới nhất: quạt = " + st.fan + "."));
        }

        Integer qLight = detectLightNo(m);
        if (qLight != null && containsAny(m, "trang thai", "dang", "co bat", "bat khong", "on khong")) {
            String val = st.light(qLight);
            if (val == null) return answer("Mình chưa thấy trạng thái đèn " + qLight + " trong telemetry gần nhất.");
            return answer(say("Đèn " + qLight + " hiện đang " + val + ".", "Theo dữ liệu mới nhất: đèn " + qLight + " = " + val + "."));
        }

        // ========== Lệnh điều khiển ==========
        boolean wantOn  = containsAny(m, "bat", "mo", "on", "cho chay", "kich hoat");
        boolean wantOff = containsAny(m, "tat", "off", "dung", "ngung");
        boolean wantOpen = containsAny(m, "mo cua", "open door");
        boolean wantLock = containsAny(m, "khoa cua", "dong cua", "lock door");
        boolean all = containsAny(m, "tat ca", "het", "all", "toan bo");

        if (wantOpen || wantLock || (containsAny(m, "cua") && (wantOn || wantOff))) {
            String cmd = wantOpen ? "DOOR_OPEN" : "DOOR_LOCK";
            if (!wantOpen && !wantLock && containsAny(m, "cua") && wantOn) cmd = "DOOR_OPEN";
            if (!wantOpen && !wantLock && containsAny(m, "cua") && wantOff) cmd = "DOOR_LOCK";

            remember(gw, "DOOR", null, DEVICE_CTRL_DEFAULT);
            return createCmd(gw, DEVICE_CTRL_DEFAULT, cmd, cmd,
                    cmd.equals("DOOR_OPEN")
                            ? say("Ok, mình đã gửi lệnh mở cửa.", "Mình mở cửa nhé.")
                            : say("Ok, mình đã khóa cửa.", "Mình đã gửi lệnh khóa cửa rồi."));
        }

        if (containsAny(m, "bom")) {
            if (!wantOn && !wantOff) return clarify("Bạn muốn bật hay tắt bơm?");
            String cmd = wantOn ? "PUMP_ON" : "PUMP_OFF";
            remember(gw, "PUMP", null, DEVICE_CTRL_DEFAULT);
            return createCmd(gw, DEVICE_CTRL_DEFAULT, cmd, cmd,
                    wantOn ? say("Đã bật bơm nước.", "Ok, mình bật bơm nhé.")
                            : say("Đã tắt bơm nước.", "Ok, mình tắt bơm nhé."));
        }

        if (containsAny(m, "quat", "fan")) {
            if (!wantOn && !wantOff) return clarify("Bạn muốn bật hay tắt quạt?");
            String cmd = wantOn ? "FAN_ON" : "FAN_OFF";
            remember(gw, "FAN", null, DEVICE_CTRL_DEFAULT);
            return createCmd(gw, DEVICE_CTRL_DEFAULT, cmd, cmd,
                    wantOn ? say("Đã bật quạt.", "Ok, mình bật quạt nhé.")
                            : say("Đã tắt quạt.", "Ok, mình tắt quạt nhé."));
        }

        boolean mentionLight = containsAny(m, "den", "light");
        Integer lightNo = detectLightNo(m);

        if (mentionLight && all && (wantOn || wantOff)) {
            String[] cmds = wantOn
                    ? new String[]{"LIGHT1_ON","LIGHT2_ON","LIGHT3_ON","LEDA1_ON"}
                    : new String[]{"LIGHT1_OFF","LIGHT2_OFF","LIGHT3_OFF","LEDA1_OFF"};
            remember(gw, "LIGHT", null, DEVICE_CTRL_DEFAULT);
            return createMany(gw, DEVICE_CTRL_DEFAULT, cmds,
                    wantOn ? say("Ok, mình bật tất cả đèn nhé.", "Đã bật toàn bộ đèn.")
                            : say("Ok, mình tắt tất cả đèn nhé.", "Đã tắt toàn bộ đèn."));
        }

        if (mentionLight && (wantOn || wantOff) && lightNo == null) {
            LastContext c = ctxOf(gw);
            if (c.lastLightNo != null) {
                return clarify("Bạn muốn " + (wantOn ? "bật" : "tắt") + " đèn nào (1/2/3/4)? Lần trước bạn dùng đèn " + c.lastLightNo + ".");
            }
            return clarify("Bạn muốn " + (wantOn ? "bật" : "tắt") + " đèn số mấy (1/2/3/4)?");
        }

        if (mentionLight && lightNo != null && (wantOn || wantOff)) {
            String cmd = mapLightCmd(lightNo, wantOn);
            remember(gw, "LIGHT", lightNo, DEVICE_CTRL_DEFAULT);
            return createCmd(gw, DEVICE_CTRL_DEFAULT, cmd, cmd,
                    wantOn ? say("Ok, mình đã bật đèn " + lightNo + " rồi.", "Đèn " + lightNo + " đã được bật nhé.")
                            : say("Ok, mình đã tắt đèn " + lightNo + ".", "Đã tắt đèn " + lightNo + " rồi nhé."));
        }

        if ((wantOn || wantOff) && !mentionLight && !containsAny(m, "bom", "quat", "cua", "lcd")) {
            LastContext c = ctxOf(gw);
            if (c.lastTarget != null) {
                String dev = nvl(c.lastDeviceId, DEVICE_CTRL_DEFAULT);

                if ("LIGHT".equals(c.lastTarget) && c.lastLightNo != null) {
                    String cmd = mapLightCmd(c.lastLightNo, wantOn);
                    return createCmd(gw, dev, cmd, cmd,
                            wantOn ? "Ok, mình bật lại đèn " + c.lastLightNo + " nhé."
                                    : "Ok, mình tắt đèn " + c.lastLightNo + " nhé.");
                }
                if ("PUMP".equals(c.lastTarget)) {
                    String cmd = wantOn ? "PUMP_ON" : "PUMP_OFF";
                    return createCmd(gw, dev, cmd, cmd,
                            wantOn ? "Ok, mình bật lại bơm nhé." : "Ok, mình tắt bơm nhé.");
                }
                if ("FAN".equals(c.lastTarget)) {
                    String cmd = wantOn ? "FAN_ON" : "FAN_OFF";
                    return createCmd(gw, dev, cmd, cmd,
                            wantOn ? "Ok, mình bật lại quạt nhé." : "Ok, mình tắt quạt nhé.");
                }
                if ("DOOR".equals(c.lastTarget)) {
                    String cmd = wantOn ? "DOOR_OPEN" : "DOOR_LOCK";
                    return createCmd(gw, dev, cmd, cmd,
                            wantOn ? "Ok, mình mở cửa nhé." : "Ok, mình khóa cửa nhé.");
                }
            }
        }

        if (wantOn || wantOff) {
            return clarify("Bạn muốn " + (wantOn ? "bật" : "tắt") + " gì? (đèn/bơm/quạt/cửa/LCD)");
        }

        return unknown();
    }

    // ====== HELP TEXT ======
    private String buildHelpText() {
        return """
✅ HƯỚNG DẪN DÙNG CHATBOT

1) Điều khiển thiết bị:
- Bật/tắt đèn: “bật đèn 1”, “tắt đèn 2”, “bật tất cả đèn”, “tắt tất cả đèn”
- Bơm: “bật bơm”, “tắt bơm”
- Quạt: “bật quạt”, “tắt quạt”
- Cửa: “mở cửa”, “khóa cửa”
- Hỏi trạng thái: “nhiệt độ bao nhiêu”, “trạng thái bơm”, “trạng thái đèn 1”, “cửa đang mở hay khóa”

2) LCD kiểu 1 (set bình thường — linh động, dài sẽ tự chạy chữ liên tục):
- “lcd1 Xin chào”
- “lcd 2 hiện Chào cậu”
- “set lcd 1 văn bản Hello các bạn nhé”
- “lcd Xin chào|123456”  (2 dòng)

3) LCD kiểu 2 (LIVE LCD — bật mode, nhắn gì cũng lên LCD, dài tự chạy chữ):
- Bật: “bật chế độ lcd” (hoặc “lcd live on”)
  + Tuỳ chọn: “bật chế độ lcd dòng 1” / “bật chế độ lcd dòng 2” / “bật chế độ lcd hai dòng”
- Tắt: “thoát lcd”
- Khi đang LIVE: bạn nhắn gì mình cũng hiện lên LCD.
- Muốn điều khiển thiết bị trong lúc LIVE: thêm “/” ở đầu, ví dụ “/bật đèn 1”.

⚠️ Lưu ý:
- Bot trả lời tiếng Việt có dấu bình thường,
- Nhưng nội dung gửi xuống LCD sẽ tự bỏ dấu (ASCII) để Arduino hiển thị.
""";
    }

    // ====== LCD Intent detection ======
    private static class LcdIntent {
        int mode;     // 1/2/3
        String text;  // text gốc (có dấu)
    }

    private LcdIntent detectLcdIntent(String msgRaw, String mNoAccent) {
        String rawTrim = msgRaw.trim();

        if (startsWithAny(mNoAccent, "lcd1", "lcd 1")) {
            String t = extractAfterFirstSpace(rawTrim);
            if (t.isBlank()) return null;
            LcdIntent it = new LcdIntent();
            it.mode = 1;
            it.text = t;
            return it;
        }
        if (startsWithAny(mNoAccent, "lcd2", "lcd 2")) {
            String t = extractAfterFirstSpace(rawTrim);
            if (t.isBlank()) return null;
            LcdIntent it = new LcdIntent();
            it.mode = 2;
            it.text = t;
            return it;
        }

        Pattern pSet = Pattern.compile("\\bset\\s*lcd\\s*(1|2)\\b(.*)$", Pattern.CASE_INSENSITIVE);
        Matcher ms = pSet.matcher(rawTrim);
        if (ms.find()) {
            int mode = Integer.parseInt(ms.group(1));
            String rest = ms.group(2) == null ? "" : ms.group(2).trim();
            rest = rest.replaceAll("^(van\\s*ban|hien|noi\\s*dung|chu)\\s+", "").trim();
            if (!rest.isBlank()) {
                LcdIntent it = new LcdIntent();
                it.mode = mode;
                it.text = rest;
                return it;
            }
        }

        Pattern pLcdLine = Pattern.compile("\\blcd\\s*(1|2)\\b\\s*(hien|hi\\s*en)?\\s*(.*)$", Pattern.CASE_INSENSITIVE);
        Matcher ml = pLcdLine.matcher(rawTrim);
        if (ml.find()) {
            String modeStr = ml.group(1);
            String rest = ml.group(3) == null ? "" : ml.group(3).trim();
            rest = rest.replaceAll("^(van\\s*ban|noi\\s*dung|chu)\\s+", "").trim();
            if (!rest.isBlank()) {
                LcdIntent it = new LcdIntent();
                it.mode = Integer.parseInt(modeStr);
                it.text = rest;
                return it;
            }
        }

        if (startsWithAny(mNoAccent, "lcd")) {
            String t = extractAfterFirstSpace(rawTrim);
            if (t.isBlank()) {
                t = rawTrim.replaceFirst("(?i)^lcd\\s*[:\\-]?\\s*", "").trim();
            } else {
                t = t.replaceAll("^(set|hien|noi\\s*dung|van\\s*ban|chu)\\s+", "").trim();
            }
            if (t.isBlank()) return null;

            LcdIntent it = new LcdIntent();
            it.mode = 3; // both lines
            it.text = t;
            return it;
        }

        return null;
    }

    // ====== COMMAND helpers (giữ nguyên) ======
    private ChatAiResponse createCmd(String gw, String deviceId, String cmd, String payload, String answer) {
        CommandResponse created = commandService.createCommand(
                CreateCommandRequest.builder()
                        .gatewayId(gw)
                        .deviceId(deviceId)
                        .cmd(cmd)
                        .payload(payload)
                        .build()
        );

        return ChatAiResponse.builder()
                .type("COMMAND")
                .answer(answer)
                .commandId(created.getId())
                .deviceId(deviceId)
                .cmd(cmd)
                .payload(payload)
                .build();
    }

    private ChatAiResponse createMany(String gw, String deviceId, String[] cmds, String answer) {
        Long lastId = null;
        for (String c : cmds) {
            CommandResponse created = commandService.createCommand(
                    CreateCommandRequest.builder()
                            .gatewayId(gw).deviceId(deviceId)
                            .cmd(c).payload(c)
                            .build()
            );
            lastId = created.getId();
        }
        return ChatAiResponse.builder()
                .type("COMMAND")
                .answer(answer)
                .commandId(lastId)
                .deviceId(deviceId)
                .cmd("MULTI")
                .payload(String.join(",", cmds))
                .build();
    }

    // ====== Telemetry parsing ======
    private static class TelemetryState {
        String l1, l2, l3, l4;
        String pump, fan, door;
        Integer temperatureC;

        String light(int n) {
            return switch (n) {
                case 1 -> l1;
                case 2 -> l2;
                case 3 -> l3;
                case 4 -> l4;
                default -> null;
            };
        }
    }

    private TelemetryState parseTelemetryState(String raw) {
        TelemetryState s = new TelemetryState();
        if (raw == null) return s;

        String up = raw.toUpperCase(Locale.ROOT);

        s.l1 = findKey(up, "L1");
        s.l2 = findKey(up, "L2");
        s.l3 = findKey(up, "L3");
        s.l4 = findKey(up, "L4");

        s.pump = findKey(up, "PUMP");
        s.fan  = findKey(up, "FAN");
        s.door = findKey(up, "DOOR");

        Integer t = findIntKey(up, "T");
        if (t != null) s.temperatureC = t;

        return s;
    }

    private String findKey(String rawUp, String key) {
        if (rawUp == null) return null;
        Pattern p = Pattern.compile("\\b" + Pattern.quote(key) + "=([A-Z_]+)\\b");
        Matcher m = p.matcher(rawUp);
        if (!m.find()) return null;

        String v = m.group(1);
        if ("TRUE".equals(v)) return "ON";
        if ("FALSE".equals(v)) return "OFF";
        return v;
    }

    private Integer findIntKey(String rawUp, String key) {
        if (rawUp == null) return null;
        Pattern p = Pattern.compile("\\b" + Pattern.quote(key) + "=(-?\\d+)\\b");
        Matcher m = p.matcher(rawUp);
        if (!m.find()) return null;

        try { return Integer.parseInt(m.group(1)); }
        catch (Exception ignored) { return null; }
    }

    // ====== device command helpers ======
    private String mapLightCmd(int lightNo, boolean on) {
        if (lightNo == 4) return on ? "LEDA1_ON" : "LEDA1_OFF";
        return "LIGHT" + lightNo + (on ? "_ON" : "_OFF");
    }

    private Integer detectLightNo(String m) {
        if (containsAny(m, "den 1", "den1", "den so 1", "light 1")) return 1;
        if (containsAny(m, "den 2", "den2", "den so 2", "light 2")) return 2;
        if (containsAny(m, "den 3", "den3", "den so 3", "light 3")) return 3;
        if (containsAny(m, "den 4", "den4", "den so 4", "light 4")) return 4;
        return null;
    }

    // ====== text helpers ======
    private static String extractAfterFirstSpace(String s) {
        if (s == null) return "";
        int i = s.indexOf(' ');
        if (i < 0) return "";
        return s.substring(i + 1).trim();
    }

    private static boolean startsWithAny(String s, String... prefixes) {
        if (s == null) return false;
        String x = s.toLowerCase(Locale.ROOT).trim();
        for (String p : prefixes) if (x.startsWith(p)) return true;
        return false;
    }

    private static boolean containsAny(String s, String... keys) {
        if (s == null) return false;
        for (String k : keys) if (s.contains(k)) return true;
        return false;
    }

    private static String nvl(String s, String def) {
        return (s == null || s.isBlank()) ? def : s;
    }

    private static String normalize(String s) {
        s = s.toLowerCase(Locale.ROOT).trim();
        s = s.replace("đ", "d");
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        s = s.replaceAll("\\s+", " ");
        return s;
    }
}
