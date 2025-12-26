package nhung.example.nhung.chatbot.lcd;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class LcdScrollScheduler {

    private final LcdScrollService scrollService;

    public LcdScrollScheduler(LcdScrollService scrollService) {
        this.scrollService = scrollService;
    }

    @Scheduled(fixedDelay = 220)
    public void tick() {
        scrollService.tick();
    }
}

