package nhung.example.nhung.chatbot;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ChatAiRequest {
    private String gatewayId;   // "gw-1"
    private String message;     // "bật đèn 1"
}

