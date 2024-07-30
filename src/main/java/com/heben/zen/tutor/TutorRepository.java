package com.heben.zen.tutor;

import com.heben.zen.user.UserBaseRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public interface TutorRepository extends UserBaseRepository<Tutor> {
}
