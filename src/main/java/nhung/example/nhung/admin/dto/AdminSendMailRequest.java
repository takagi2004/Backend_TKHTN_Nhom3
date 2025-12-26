package nhung.example.nhung.admin.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter
public class AdminSendMailRequest {
    // nếu null/empty -> gửi ALL
    private List<Long> userIds;

    // nếu muốn gửi theo email cụ thể (optional)
    private List<String> emails;

    private String subject;
    private String content;      // HTML hoặc text
    private boolean html = true;
}
