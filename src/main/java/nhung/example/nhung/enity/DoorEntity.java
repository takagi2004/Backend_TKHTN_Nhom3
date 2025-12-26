package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "doors")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class DoorEntity {

    public enum DoorState { OPEN, CLOSED, OPENING, CLOSING }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoorState state = DoorState.CLOSED;

    @Column(nullable = false)
    private boolean locked = false;
}
