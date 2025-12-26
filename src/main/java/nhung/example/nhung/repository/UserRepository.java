package nhung.example.nhung.repository;

import nhung.example.nhung.enity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    boolean existsByUsername(String username);
    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);
    List<UserEntity> findAllByEnabledTrue();
    // ✅ Lấy tất cả email đã đăng ký + đã xác thực (tùy bạn đang đặt cờ là verified/enabled)
    @Query("""
           select u.email
           from UserEntity u
           where u.email is not null
             and trim(u.email) <> ''
           """)
    List<String> findAllEmails();


    // dùng cho Admin list search
    @Query("""
        select u from UserEntity u
        where lower(u.username) like lower(concat('%', :q, '%'))
           or lower(u.email) like lower(concat('%', :q, '%'))
           or lower(u.fullName) like lower(concat('%', :q, '%'))
    """)
    List<UserEntity> search(@Param("q") String q);
}

