package nhung.example.nhung.login_register.register;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterResponse {
    private String message;

    private String username;
    private String email;
    private String fullName;

    private boolean enabled;     // false vì chưa verify
    private List<String> roles;  // ["OPERATOR"]
}

