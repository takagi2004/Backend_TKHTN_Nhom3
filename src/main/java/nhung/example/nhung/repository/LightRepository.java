package nhung.example.nhung.repository;
import nhung.example.nhung.enity.LightEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LightRepository extends JpaRepository<LightEntity, Long> {
    boolean existsByIndex(int index);
    Optional<LightEntity> findByIndex(int index);
}


