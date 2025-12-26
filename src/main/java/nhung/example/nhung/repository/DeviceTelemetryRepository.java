package nhung.example.nhung.repository;

import nhung.example.nhung.enity.DeviceTelemetryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DeviceTelemetryRepository extends JpaRepository<DeviceTelemetryEntity, Long>,
        JpaSpecificationExecutor<DeviceTelemetryEntity> {

    List<DeviceTelemetryEntity> findTop50ByGatewayIdAndDeviceIdOrderByCreatedAtDesc(String gatewayId, String deviceId);
    List<DeviceTelemetryEntity> findTop50ByGatewayIdOrderByCreatedAtDesc(String gatewayId);
    Optional<DeviceTelemetryEntity> findTop1ByGatewayIdOrderByCreatedAtDesc(String gatewayId);
    Optional<DeviceTelemetryEntity> findTop1ByGatewayIdAndDeviceIdOrderByCreatedAtDesc(String gatewayId, String deviceId);

    boolean existsByGatewayIdAndDeviceIdAndCreatedAtAfter(String gatewayId, String deviceId, Instant after);
}
