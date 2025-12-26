package nhung.example.nhung.admin.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AdminCreateUserRequest {
    private String username;
    private String email;
    private String password;
    private String fullName;
    private boolean enabled = true;
    private List<String> roles; // ["ADMIN"] | ["OPERATOR"] | ["VIEWER"]
}
