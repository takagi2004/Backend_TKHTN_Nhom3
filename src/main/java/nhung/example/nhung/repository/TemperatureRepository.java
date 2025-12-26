package nhung.example.nhung.repository;

import nhung.example.nhung.enity.TemperatureEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TemperatureRepository extends JpaRepository<TemperatureEntity, Long> {
    Optional<TemperatureEntity> findTopByOrderByMeasuredAtDesc();
}

