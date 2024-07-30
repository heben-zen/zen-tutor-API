package com.heben.zen.login.session_token;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public interface SessionTokenRepository extends JpaRepository<SessionToken, Long> {

    @Query("SELECT t FROM SessionToken t WHERE t.tutor_id = ?1 AND t.token = ?2")
    Optional<SessionToken> findTutorSessionToken(long id, String token);
    @Query("SELECT t FROM SessionToken t WHERE t.student_id = ?1 AND t.token = ?2")
    Optional<SessionToken> findStudentSessionToken(long id, String token);
    @Query(value = "SELECT expired FROM session_token WHERE username = ? AND token = ?", nativeQuery = true)
    boolean isSessionTokenExpired(String username, String token);

    @Transactional(readOnly = false)
    @Modifying
    @Query(value = "DELETE FROM session_token WHERE username = ? AND token = ?", nativeQuery = true)
    void deleteSessionToken(String username, String token);

    @Modifying
    @Transactional(readOnly = false)
    @Query(value = "DELETE FROM SessionToken s WHERE s.tutor_id = ?1 OR s.student_id = ?1")
    void deleteAllSessionTokensForUser(long id);
}
