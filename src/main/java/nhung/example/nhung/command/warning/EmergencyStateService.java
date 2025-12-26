package nhung.example.nhung.command.warning;

import org.springframework.stereotype.Service;

@Service
public class EmergencyStateService {

    private volatile State current;

    public record State(boolean enabled, String gatewayId) {}

    public void set(boolean enabled, String gatewayId) {
        current = new State(enabled, gatewayId);
    }

    public State getCurrent() {
        return current;
    }
}
