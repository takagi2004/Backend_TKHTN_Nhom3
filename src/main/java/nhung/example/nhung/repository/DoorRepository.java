package nhung.example.nhung.repository;

import nhung.example.nhung.enity.DoorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoorRepository extends JpaRepository<DoorEntity, Long> {
}

