package nhung.example.nhung.repository;

import nhung.example.nhung.enity.RoleEntity;
import nhung.example.nhung.enity.UserEntity;
import nhung.example.nhung.enity.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRoleRepository extends JpaRepository<UserRoleEntity, Long> {

    List<UserRoleEntity> findByUser(UserEntity user);
    List<UserRoleEntity> findByRole(RoleEntity role);

    boolean existsByUserAndRole(UserEntity user, RoleEntity role);

    Optional<UserRoleEntity> findByUserIdAndRoleId(Long userId, Long roleId);

    @Modifying
    @Query("delete from UserRoleEntity ur where ur.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    // ✅ ADD THIS
    @Query("select ur.role.name from UserRoleEntity ur where ur.user.username = :username")
    List<String> findRoleNamesByUsername(@Param("username") String username);
}


