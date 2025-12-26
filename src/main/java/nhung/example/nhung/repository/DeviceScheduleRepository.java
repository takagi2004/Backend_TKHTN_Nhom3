package nhung.example.nhung.repository;

import nhung.example.nhung.enity.DeviceScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface DeviceScheduleRepository extends JpaRepository<DeviceScheduleEntity, Long> {

    List<DeviceScheduleEntity> findTop200ByStatusAndNextRunAtLessThanEqualOrderByNextRunAtAsc(
            DeviceScheduleEntity.Status status, Instant now
    );

    List<DeviceScheduleEntity> findByGatewayIdOrderByIdDesc(String gatewayId);

    List<DeviceScheduleEntity> findByGatewayIdAndDeviceIdOrderByIdDesc(String gatewayId, String deviceId);
}

