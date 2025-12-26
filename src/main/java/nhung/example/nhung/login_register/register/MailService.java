package nhung.example.nhung.login_register.register;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend.verify-url:http://160.191.242.100:8080/api/auth/verify}")
    private String verifyPageUrl;

    @Value("${spring.mail.username:no-reply@example.com}")
    private String from;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerifyEmail(String to, String token) {
        String link = verifyPageUrl + "?token=" + token;

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(to);
        mail.setSubject("Xác nhận đăng ký tài khoản");
        mail.setText("Chào bạn,\n\nBấm link để xác nhận email:\n" + link +
                "\n\nLink sẽ hết hạn sau một thời gian.\n\nThanks!");
        mailSender.send(mail);
    }
    public void sendEmergencyEmail(String to, String subject, String text) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(text);
        mailSender.send(mail);
    }
    public void send(String subject, String content, boolean html, List<String> to) {
        if (to == null || to.isEmpty()) return;

        MimeMessage msg = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(msg, false, StandardCharsets.UTF_8.name());
            helper.setTo(to.toArray(new String[0]));
            helper.setSubject(subject);
            helper.setText(content, html);

            mailSender.send(msg);
        } catch (Exception e) {
            throw new RuntimeException("Send mail failed: " + e.getMessage(), e);
        }
    }

}

