package dev.discorde.server;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServerRepository extends JpaRepository<CommunityServer, UUID> {

    @Query("select s from CommunityServer s where s.id in "
            + "(select m.serverId from Membership m where m.userId = :userId) order by s.name")
    List<CommunityServer> findAllForUser(@Param("userId") UUID userId);
}
