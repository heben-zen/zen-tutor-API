package com.heben.zen.registration.token;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ConfirmationTokenRepository extends JpaRepository<ConfirmationToken, Long> {
    Optional<ConfirmationToken> findByToken(String Token);

    @Transactional
    @Modifying
    @Query("UPDATE ConfirmationToken c SET c.confirmedAt = ?2 WHERE c.token = ?1")
    int updateConfirmedAt(String token, LocalDateTime now);

    @Transactional
    @Modifying
    @Query("DELETE FROM ConfirmationToken c WHERE c.user.id = ?1")
    void deleteByUserID(Long user_id);

    @Query("SELECT c FROM ConfirmationToken c WHERE c.user.id = ?1")
    Optional<ConfirmationToken> findByUserID(Long userID);

    @Query("SELECT c FROM ConfirmationToken c WHERE c.user.id = ?1")
    List<ConfirmationToken> findAllByUser(long userID);

    @Query("SELECT c FROM ConfirmationToken c WHERE c.user.id = ?1 AND c.confirmedAt IS NULL ORDER BY c.createdAt DESC ")
    Optional<ConfirmationToken> findNotConfirmedByUserID(Long id);
}
