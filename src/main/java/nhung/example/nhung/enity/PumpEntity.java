package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pumps")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class PumpEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "is_on", nullable = false)
    private boolean isOn;

    @Column
    private Integer speed;
}
