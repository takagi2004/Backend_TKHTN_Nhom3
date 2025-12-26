package nhung.example.nhung.admin.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AdminUpdateUserRequest {
    private String email;
    private String fullName;
    private Boolean enabled;
}

