package nhung.example.nhung.command.warning;

import nhung.example.nhung.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emergency")
public class EmergencyController {

    private final EmergencyService emergencyService;
    private final UserRepository userRepo;

    public EmergencyController(EmergencyService emergencyService, UserRepository userRepo) {
        this.emergencyService = emergencyService;
        this.userRepo = userRepo;
    }

    @PostMapping("/{gatewayId}")
    public ResponseEntity<?> trigger(@PathVariable String gatewayId,
                                     @RequestBody EmergencyRequest req) {

        List<String> emails = userRepo.findAllEmails();
        emergencyService.trigger(gatewayId, req, emails);
        return ResponseEntity.ok().build();
    }

}
