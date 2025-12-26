package nhung.example.nhung.admin.dto;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nhung.example.nhung.enity.UserEntity;
import nhung.example.nhung.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class UserSessionFilter extends OncePerRequestFilter {

    private final UserRepository userRepo;
    private final UserSessionService sessionService;

    public UserSessionFilter(UserRepository userRepo, UserSessionService sessionService) {
        this.userRepo = userRepo;
        this.sessionService = sessionService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && auth.getName() != null) {
                UserEntity u = userRepo.findByUsername(auth.getName()).orElse(null);
                sessionService.touch(u, extractIp(req), req.getHeader("User-Agent"));
            }
        } catch (Exception ignored) {}

        chain.doFilter(req, res);
    }

    private String extractIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        return req.getRemoteAddr();
    }
}
