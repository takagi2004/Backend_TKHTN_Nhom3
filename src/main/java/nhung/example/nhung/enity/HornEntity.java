package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "horns")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class HornEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "is_on", nullable = false)
    private boolean isOn;

    @Column
    private Integer volume;

    @Column(name = "duration_ms")
    private Integer durationMs;
}
