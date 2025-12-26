package nhung.example.nhung.enity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lcd_texts", uniqueConstraints = {
        @UniqueConstraint(name = "uk_lcd_index", columnNames = "lcd_index")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class LcdTextEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lcd_index", nullable = false)
    private Integer index; // 1..2

    @Column(nullable = false, length = 64)
    private String line1 = "";

    @Column(nullable = false, length = 64)
    private String line2 = "";

    @Column(nullable = false)
    private boolean backlight = true;
}
