package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lights")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class LightEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Giữ tên field là index để repository existsByIndex(...) chạy đúng
    // Nhưng cột DB đổi thành light_index để tránh đụng keyword/đỡ rối
    @Column(name = "light_index", nullable = false)
    private int index;

    @Column(name = "is_on", nullable = false)
    private boolean isOn;

    @Column
    private Integer brightness;
}
