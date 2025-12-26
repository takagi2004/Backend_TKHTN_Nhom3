package nhung.example.nhung.login_register.register;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterRequest {
    private String username;
    private String email;
    private String password;
    private String fullName;
}

