package nhung.example.nhung.admin;

import nhung.example.nhung.command.warning.EmergencyRequest;
import nhung.example.nhung.command.warning.EmergencyService;
import nhung.example.nhung.command.warning.EmergencyStateService;
import nhung.example.nhung.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminEmergencyService {

    private final EmergencyService emergencyService;
    private final EmergencyStateService emergencyStateService;
    private final UserRepository userRepo;

    public AdminEmergencyService(EmergencyService emergencyService,
                                 EmergencyStateService emergencyStateService,
                                 UserRepository userRepo) {
        this.emergencyService = emergencyService;
        this.emergencyStateService = emergencyStateService;
        this.userRepo = userRepo;
    }

    public EmergencyStateService.State state() {
        return emergencyStateService.getCurrent();
    }

    @Transactional
    public void trigger(String gatewayId, EmergencyRequest req) {
        List<String> emails = userRepo.findAllEmails();
        emergencyService.trigger(gatewayId, req, emails);
    }
}

