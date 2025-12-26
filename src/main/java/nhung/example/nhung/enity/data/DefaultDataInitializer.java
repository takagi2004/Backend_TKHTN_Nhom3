package nhung.example.nhung.enity.data;

import nhung.example.nhung.enity.*;
import nhung.example.nhung.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;
import java.util.Optional;

@Configuration
public class DefaultDataInitializer {

    @Bean
    CommandLineRunner initDefaultData(
            LightRepository lightRepository,
            LcdTextRepository lcdTextRepository,
            DoorRepository doorRepository,
            PumpRepository pumpRepository,
            FanRepository fanRepository,
            HornRepository hornRepository,
            TemperatureRepository temperatureRepository,
            RoleRepository roleRepository,
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            BCryptPasswordEncoder encoder
    ) {
        return args -> {

            // ===================== ROLES =====================
            RoleEntity adminRole = ensureRole(roleRepository, "ADMIN", "Full quyền hệ thống");
            RoleEntity operatorRole = ensureRole(roleRepository, "OPERATOR", "Điều khiển thiết bị");
            RoleEntity viewerRole = ensureRole(roleRepository, "VIEWER", "Chỉ xem");

            // ===================== LIGHTS (4 cái: index 1..4) =====================
            // LIGHTS
            for (int i = 1; i <= 4; i++) {
                if (!lightRepository.existsByIndex(i)) {
                    lightRepository.save(LightEntity.builder()
                            .index(i)
                            .isOn(false)
                            .brightness(0)
                            .build());
                }
            }

            // ===================== LCD (2 cái: index 1..2) =====================
            for (int i = 1; i <= 2; i++) {
                if (!lcdTextRepository.existsByIndex(i)) {
                    lcdTextRepository.save(LcdTextEntity.builder()
                            .index(i)
                            .line1("")
                            .line2("")
                            .backlight(true)
                            .build());
                }
            }

            // ===================== DOOR (1 record) =====================
            if (doorRepository.count() == 0) {
                doorRepository.save(DoorEntity.builder()
                        .state(DoorEntity.DoorState.CLOSED)
                        .locked(false)
                        .build());
            }

            // PUMP
            if (pumpRepository.count() == 0) {
                pumpRepository.save(PumpEntity.builder()
                        .isOn(false)
                        .speed(0)
                        .build());
            }

            // ===================== FAN (1 record) =====================
            if (fanRepository.count() == 0) {
                fanRepository.save(FanEntity.builder()
                        .isOn(false)
                        .level(0)
                        .build());
            }

            // HORN
            if (hornRepository.count() == 0) {
                hornRepository.save(HornEntity.builder()
                        .isOn(false)
                        .volume(50)
                        .durationMs(500)
                        .build());
            }

            // ===================== TEMPERATURE (1 record latest) =====================
            // Nếu bạn muốn luôn có 1 nhiệt độ mặc định
            if (temperatureRepository.count() == 0) {
                temperatureRepository.save(TemperatureEntity.builder()
                        .value(25.0)
                        .unit("C")
                        .measuredAt(Instant.now())
                        .build());
            }

            // Bạn muốn log ra console thì uncomment:
            // System.out.println("✅ Default data initialized!");
        };
    }

    private RoleEntity ensureRole(RoleRepository roleRepository, String name, String desc) {
        Optional<RoleEntity> existing = roleRepository.findByName(name);
        return existing.orElseGet(() -> roleRepository.save(
                RoleEntity.builder()
                        .name(name)
                        .description(desc)
                        .build()
        ));
    }
}

