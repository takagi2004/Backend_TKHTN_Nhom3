package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fans")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class FanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "is_on", nullable = false)
    private boolean isOn;

    @Column
    private Integer level; // tuỳ (1..3 hoặc 0..100)
}
