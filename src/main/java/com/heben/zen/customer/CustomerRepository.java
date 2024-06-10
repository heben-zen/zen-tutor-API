package com.heben.zen.customer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("SELECT u FROM Customer u WHERE u.email = ?1")
    Optional<Customer> findUserByEmail(String email);

    @Transactional
    @Modifying
    @Query("UPDATE Customer u SET u.enabled = true WHERE  u.email = ?1")
    int enableUser(String email);
}
