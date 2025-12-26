package nhung.example.nhung.login_register;

import nhung.example.nhung.config.JWT.JwtTokenProvider;
import nhung.example.nhung.enity.UserEntity;
import nhung.example.nhung.login_register.login.LoginRequest;
import nhung.example.nhung.login_register.login.LoginResponse;
import nhung.example.nhung.login_register.register.RegisterRequest;
import nhung.example.nhung.login_register.register.RegisterResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AuthService authService,
                          AuthenticationManager authenticationManager,
                          JwtTokenProvider jwtTokenProvider) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest req) {
        UserEntity user = authService.register(req);

        RegisterResponse resp = RegisterResponse.builder()
                .message("Đăng ký thành công. Vui lòng kiểm tra email để xác nhận.")
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .enabled(user.isEnabled())
                .roles(List.of("OPERATOR"))
                .build();

        return ResponseEntity.status(201).body(resp); // <-- 201
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verify(@RequestParam("token") String token) {
        authService.verifyEmail(token);
        return ResponseEntity.ok(
                nhung.example.nhung.login_register.register.MessageResponse.builder()
                        .message("Xác nhận email thành công. Bạn có thể đăng nhập.")
                        .build()
        );
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        String token = jwtTokenProvider.generateToken(authentication);

        return ResponseEntity.ok(LoginResponse.builder()
                .username(req.getUsername())
                .token(token)
                .build());
    }
}
