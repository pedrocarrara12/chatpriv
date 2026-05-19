package com.companychat.repository;

import com.companychat.entity.Conversation;
import com.companychat.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    @Query("""
            select c from Conversation c
            where (c.participantA = :first and c.participantB = :second)
               or (c.participantA = :second and c.participantB = :first)
            """)
    Optional<Conversation> findBetween(@Param("first") User first, @Param("second") User second);

    @Query("""
            select c from Conversation c
            where c.participantA = :user or c.participantB = :user
            order by c.updatedAt desc
            """)
    List<Conversation> findAllForUser(@Param("user") User user);
}
