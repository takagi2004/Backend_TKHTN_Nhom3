package nhung.example.nhung.repository;

import nhung.example.nhung.enity.UserSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSessionEntity, Long> {

    Optional<UserSessionEntity> findTop1ByUserIdOrderByLastSeenAtDesc(Long userId);

    List<UserSessionEntity> findByLastSeenAtAfterOrderByLastSeenAtDesc(Instant after);

    long countByLastSeenAtAfter(Instant after);

    void deleteByLastSeenAtBefore(Instant before);

    // ✅ THÊM: lấy session mới nhất của mỗi user trong cửa sổ online
    @Query("""
        select s from UserSessionEntity s
        where s.lastSeenAt >= :after
          and s.id in (
              select max(s2.id) from UserSessionEntity s2
              where s2.lastSeenAt >= :after
              group by s2.userId
          )
        order by s.lastSeenAt desc
    """)
    List<UserSessionEntity> findLatestSessionPerUserOnline(Instant after);
    void deleteByUserId(Long userId);

}
