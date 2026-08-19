package dev.discorde.message;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    List<Message> findAllByChannelIdAndCreatedAtLessThanOrderByCreatedAtDescIdDesc(
            UUID channelId, Instant before, Pageable pageable);
}
