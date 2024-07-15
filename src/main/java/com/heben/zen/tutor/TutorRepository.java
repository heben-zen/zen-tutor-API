package com.heben.zen.tutor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public interface TutorRepository extends JpaRepository<Tutor, Long>{
    @Query("SELECT u FROM Tutor u WHERE u.email = ?1")
    Optional<Tutor> findTutorByEmail(String email);

    @Transactional
    @Modifying
    @Query("UPDATE Tutor u SET u.enabled = true WHERE u.email = ?1")
    int enableTutor(String email);

    @Transactional
    @Modifying
    @Query("UPDATE Tutor u SET u.profile_picture_name = ?2 WHERE u.email = ?1")
    void updateProfilePicture(String email, String profilePictureName);
}
