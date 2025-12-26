package nhung.example.nhung.repository;

import nhung.example.nhung.enity.ChatMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessageEntity, Long> {

    List<ChatMessageEntity> findTop50BySessionIdOrderByCreatedAtDesc(String sessionId);

    List<ChatMessageEntity> findTop50ByUserIdOrderByCreatedAtDesc(Long userId);
}

