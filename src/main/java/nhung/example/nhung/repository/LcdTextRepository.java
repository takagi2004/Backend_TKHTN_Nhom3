package nhung.example.nhung.repository;

import nhung.example.nhung.enity.LcdTextEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LcdTextRepository extends JpaRepository<LcdTextEntity, Long> {
    Optional<LcdTextEntity> findByIndex(Integer index);
    boolean existsByIndex(Integer index);
    Optional<LcdTextEntity> findByIndex(int index);
}

