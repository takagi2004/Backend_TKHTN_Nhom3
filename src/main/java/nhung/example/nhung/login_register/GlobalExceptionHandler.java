package nhung.example.nhung.login_register;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Lỗi validate: username/email đã tồn tại
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity
                .badRequest() // HTTP 400
                .body(Map.of(
                        "message", ex.getMessage()
                ));
    }

    // Lỗi logic hệ thống (role chưa tồn tại, ...)
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity
                .internalServerError() // HTTP 500
                .body(Map.of(
                        "message", ex.getMessage()
                ));
    }
}

