package nhung.example.nhung.repository;

import jakarta.transaction.Transactional;
import nhung.example.nhung.enity.DeviceCommandEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface DeviceCommandRepository extends JpaRepository<DeviceCommandEntity, Long>,
        JpaSpecificationExecutor<DeviceCommandEntity> {

    Optional<DeviceCommandEntity> findFirstByGatewayIdAndStatusOrderByCreatedAtAsc(
            String gatewayId, DeviceCommandEntity.Status status
    );

    boolean existsByGatewayIdAndDeviceIdAndCmdAndStatus(
            String gatewayId, String deviceId, String cmd, DeviceCommandEntity.Status status
    );

    @Transactional
    @Modifying
    @Query("""
        delete from DeviceCommandEntity c
        where c.gatewayId = :gatewayId
          and c.deviceId = :deviceId
          and c.status = nhung.example.nhung.enity.DeviceCommandEntity.Status.PENDING
          and (c.cmd like 'LIGHT%')
    """)
    int deletePendingLights(@Param("gatewayId") String gatewayId,
                            @Param("deviceId") String deviceId);

    @Transactional
    @Modifying
    @Query("""
        delete from DeviceCommandEntity c
        where c.gatewayId = :gatewayId
          and c.deviceId = :deviceId
          and c.status = nhung.example.nhung.enity.DeviceCommandEntity.Status.PENDING
          and (c.cmd like 'ALARM%')
    """)
    int deletePendingAlarm(@Param("gatewayId") String gatewayId,
                           @Param("deviceId") String deviceId);

    @Modifying
    @Query("""
      delete from DeviceCommandEntity c
      where c.gatewayId = :gw
        and c.deviceId = :dev
        and c.status = nhung.example.nhung.enity.DeviceCommandEntity.Status.PENDING
    """)
    int deleteAllPending(@Param("gw") String gatewayId, @Param("dev") String deviceId);
}
