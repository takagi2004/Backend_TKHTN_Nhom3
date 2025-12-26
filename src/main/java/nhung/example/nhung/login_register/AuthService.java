package nhung.example.nhung.login_register;

import nhung.example.nhung.enity.EmailVerificationTokenEntity;
import nhung.example.nhung.enity.RoleEntity;
import nhung.example.nhung.enity.UserEntity;
import nhung.example.nhung.enity.UserRoleEntity;
import nhung.example.nhung.login_register.register.MailService;
import nhung.example.nhung.login_register.register.RegisterRequest;
import nhung.example.nhung.repository.EmailVerificationTokenRepository;
import nhung.example.nhung.repository.RoleRepository;
import nhung.example.nhung.repository.UserRepository;
import nhung.example.nhung.repository.UserRoleRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final BCryptPasswordEncoder encoder;
    private final MailService mailService;

    private static final Duration TOKEN_TTL = Duration.ofMinutes(30);

    public AuthService(UserRepository userRepository,
                       EmailVerificationTokenRepository tokenRepository,
                       RoleRepository roleRepository,
                       UserRoleRepository userRoleRepository,
                       BCryptPasswordEncoder encoder,
                       MailService mailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.encoder = encoder;
        this.mailService = mailService;
    }

    @Transactional
    public UserEntity register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tại");
        }

        // 1) tạo user
        UserEntity user = userRepository.save(UserEntity.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .passwordHash(encoder.encode(req.getPassword()))
                .enabled(false)
                .fullName(req.getFullName())
                .build());

        // 2) gán role mặc định OPERATOR
        RoleEntity operatorRole = roleRepository.findByName("OPERATOR")
                .orElseThrow(() -> new IllegalStateException("Role OPERATOR chưa tồn tại"));

        userRoleRepository.save(UserRoleEntity.builder()
                .user(user)
                .role(operatorRole)
                .build());

        // 3) tạo token verify + gửi mail
        String token = UUID.randomUUID().toString().replace("-", "");
        EmailVerificationTokenEntity evt = tokenRepository.save(
                EmailVerificationTokenEntity.builder()
                        .token(token)
                        .user(user)
                        .used(false)
                        .expiresAt(Instant.now().plus(TOKEN_TTL))
                        .createdAt(Instant.now())
                        .build()
        );

        mailService.sendVerifyEmail(user.getEmail(), evt.getToken());

        return user;
    }

    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationTokenEntity evt = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Token không tồn tại"));

        if (evt.isUsed()) throw new IllegalArgumentException("Token đã được sử dụng");
        if (evt.getExpiresAt().isBefore(Instant.now())) throw new IllegalArgumentException("Token đã hết hạn");

        UserEntity user = evt.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        evt.setUsed(true);
        tokenRepository.save(evt);
    }
}
