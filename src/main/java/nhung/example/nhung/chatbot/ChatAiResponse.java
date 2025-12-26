package nhung.example.nhung.chatbot;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatAiResponse {
    private String type;        // "COMMAND" | "ANSWER" | "UNKNOWN"
    private String answer;      // trả lời như người thật
    private Long commandId;     // nếu có tạo command
    private String deviceId;    // arduino-1/2
    private String cmd;         // LIGHT1_ON...
    private String payload;     // payload gửi xuống C#
}

