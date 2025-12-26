package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "emergency_state")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class EmergencyStateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean enabled;

    private String reason;

    private Instant startedAt;
}

