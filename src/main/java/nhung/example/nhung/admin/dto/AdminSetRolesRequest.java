package nhung.example.nhung.admin.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter
public class AdminSetRolesRequest {
    private List<String> roles;
}
