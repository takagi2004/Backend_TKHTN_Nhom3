package nhung.example.nhung.repository;

import nhung.example.nhung.enity.ActivityLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLogEntity, Long>,
        JpaSpecificationExecutor<ActivityLogEntity> {

    List<ActivityLogEntity> findTop200ByOrderByCreatedAtDesc();

    List<ActivityLogEntity> findTop200ByUser_IdOrderByCreatedAtDesc(Long userId);

    List<ActivityLogEntity> findByCreatedAtBetweenOrderByCreatedAtDesc(Instant from, Instant to);

    List<ActivityLogEntity> findTop200ByTargetTypeAndTargetIndexOrderByCreatedAtDesc(
            ActivityLogEntity.TargetType targetType,
            Integer targetIndex
    );

    // ✅ all theo gateway
    List<ActivityLogEntity> findTop200ByGatewayIdOrderByCreatedAtDesc(String gatewayId);

    // ✅ theo gateway + device
    List<ActivityLogEntity> findTop200ByGatewayIdAndDeviceIdOrderByCreatedAtDesc(String gatewayId, String deviceId);

    // ✅ theo gateway + targetType (+ index/id tùy)
    List<ActivityLogEntity> findTop200ByGatewayIdAndTargetTypeOrderByCreatedAtDesc(
            String gatewayId,
            ActivityLogEntity.TargetType targetType
    );

    List<ActivityLogEntity> findTop200ByGatewayIdAndTargetTypeAndTargetIndexOrderByCreatedAtDesc(
            String gatewayId,
            ActivityLogEntity.TargetType targetType,
            Integer targetIndex
    );

    List<ActivityLogEntity> findTop200ByGatewayIdAndTargetTypeAndTargetIdOrderByCreatedAtDesc(
            String gatewayId,
            ActivityLogEntity.TargetType targetType,
            Long targetId
    );
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update ActivityLogEntity a set a.user = null where a.user.id = :userId")
    void detachUser(@Param("userId") Long userId);

    List<ActivityLogEntity> findTop200ByTargetTypeAndTargetIdOrderByCreatedAtDesc(
            ActivityLogEntity.TargetType targetType,
            Long targetId
    );

}
