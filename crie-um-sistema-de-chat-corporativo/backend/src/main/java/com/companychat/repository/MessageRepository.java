package com.companychat.repository;

import com.companychat.entity.Conversation;
import com.companychat.entity.Message;
import com.companychat.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    List<Message> findByConversationOrderBySentAtAsc(Conversation conversation, Pageable pageable);

    Optional<Message> findFirstByConversationOrderBySentAtDesc(Conversation conversation);

    @Modifying
    @Query("""
            update Message m
               set m.readAt = :readAt
             where m.conversation = :conversation
               and m.recipient = :recipient
               and m.readAt is null
            """)
    int markConversationAsRead(@Param("conversation") Conversation conversation,
                               @Param("recipient") User recipient,
                               @Param("readAt") Instant readAt);
}
