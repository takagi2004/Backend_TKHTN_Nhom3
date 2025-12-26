package nhung.example.nhung.chatbot.controler_service;

import nhung.example.nhung.chatbot.ChatAiRequest;
import nhung.example.nhung.chatbot.ChatAiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class ChatAiController {

    private final ChatAiService svc;
    public ChatAiController(ChatAiService svc) {
        this.svc = svc;
    }
    @PostMapping("/chat")
    public ResponseEntity<ChatAiResponse> chat(@RequestBody ChatAiRequest req) {
        return ResponseEntity.ok(svc.handle(req));
    }
}

