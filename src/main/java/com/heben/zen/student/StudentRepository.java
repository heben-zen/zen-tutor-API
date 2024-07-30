package com.heben.zen.student;

import com.heben.zen.user.UserBaseRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public interface StudentRepository extends UserBaseRepository<Student> {
}
