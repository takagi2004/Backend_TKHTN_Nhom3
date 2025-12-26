package nhung.example.nhung.command;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class AckRequest {
    private String status; // "SENT" | "DONE" | "FAILED"
    private String note;
}

