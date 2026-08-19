package dev.discorde.server;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipRepository extends JpaRepository<Membership, UUID> {

    boolean existsByServerIdAndUserId(UUID serverId, UUID userId);
}
