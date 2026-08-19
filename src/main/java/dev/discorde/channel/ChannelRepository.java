package dev.discorde.channel;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChannelRepository extends JpaRepository<Channel, UUID> {

    List<Channel> findAllByServerIdOrderByName(UUID serverId);

    boolean existsByServerIdAndName(UUID serverId, String name);
}
