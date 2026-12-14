package com.ibank.repository;

import com.ibank.domain.entity.Message;
import com.ibank.domain.enums.MessageSender;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByUserIdOrderByCreatedAtAscIdAsc(Long userId);

    Optional<Message> findByIdAndUserId(Long id, Long userId);

    long countByUserIdAndSenderAndReadFalse(Long userId, MessageSender sender);

    @Modifying
    @Query("update Message m set m.read = true where m.user.id = :userId and m.read = false")
    int markAllRead(@Param("userId") Long userId);
}
