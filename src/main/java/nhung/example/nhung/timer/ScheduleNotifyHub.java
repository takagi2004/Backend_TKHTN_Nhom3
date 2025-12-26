package nhung.example.nhung.timer;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ScheduleNotifyHub {

    // key = gatewayId|deviceId
    private final Map<String, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    private String key(String gw, String dev) {
        return (gw == null ? "" : gw.trim()) + "|" + (dev == null ? "" : dev.trim());
    }

    public SseEmitter subscribe(String gatewayId, String deviceId) {
        SseEmitter emitter = new SseEmitter(0L); // no timeout
        String k = key(gatewayId, deviceId);

        emitters.computeIfAbsent(k, __ -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> remove(k, emitter));
        emitter.onTimeout(() -> remove(k, emitter));
        emitter.onError((e) -> remove(k, emitter));

        // ping đầu để FE biết đã connect
        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data("ok@" + Instant.now().toString()));
        } catch (IOException e) {
            remove(k, emitter);
        }

        return emitter;
    }

    private void remove(String k, SseEmitter emitter) {
        List<SseEmitter> list = emitters.get(k);
        if (list != null) {
            list.remove(emitter);
            if (list.isEmpty()) emitters.remove(k);
        }
    }

    public void publish(String gatewayId, String deviceId, ScheduleNotifyEvent evt) {
        String k = key(gatewayId, deviceId);
        List<SseEmitter> list = emitters.get(k);
        if (list == null || list.isEmpty()) return;

        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event()
                        .name("schedule")
                        .data(evt));
            } catch (IOException e) {
                remove(k, emitter);
            }
        }
    }
}

