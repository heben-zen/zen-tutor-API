package com.heben.zen.user;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public interface UserRepository extends UserBaseRepository<User> {
    @Modifying
    @Query("UPDATE zen_user u SET u.is_tutor = ?2, u.userRole = ?3 WHERE u.id = ?1")
    int setIsTutor(Long id, int is_tutor, UserRole userRole);
}
