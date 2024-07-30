package com.heben.zen.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
public interface UserBaseRepository<T extends User> extends JpaRepository<T, Long> {
    @Query("SELECT u FROM #{#entityName} u WHERE u.email = ?1")
    Optional<T> findByEmail(String email);

    @Transactional
    @Modifying
    @Query("UPDATE #{#entityName} u SET u.enabled = true WHERE u.email = ?1")
    int enableUser(String email);

    @Transactional
    @Modifying
    @Query("UPDATE #{#entityName} u SET u.profilePicture_name = ?2 WHERE u.email = ?1")
    void updateProfilePicture(String email, String profilePictureName);

}
