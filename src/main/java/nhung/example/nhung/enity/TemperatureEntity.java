package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "temperature")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class TemperatureEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double value;

    @Column(nullable = false, length = 10)
    private String unit = "C";

    @Column(nullable = false)
    private Instant measuredAt = Instant.now();
}
