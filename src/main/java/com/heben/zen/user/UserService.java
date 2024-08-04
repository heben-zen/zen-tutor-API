package com.heben.zen.user;

import com.heben.zen.login.session_token.SessionTokenService;
import com.heben.zen.registration.token.ConfirmationTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final ConfirmationTokenService confirmationTokenService;
    private final EntityManager entityManager;
    private final SessionTokenService sessionTokenService;

    public UserService(UserRepository userRepository, ConfirmationTokenService confirmationTokenService, EntityManager entityManager, SessionTokenService sessionTokenService) {
        this.userRepository = userRepository;
        this.confirmationTokenService = confirmationTokenService;
        this.entityManager = entityManager;
        this.sessionTokenService = sessionTokenService;
    }

    public void enableUser(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalStateException("User with email " + email + " not found"));
        user.setEnabled(true);
        userRepository.save(user);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User with email " + email + " not found"));
    }

    public User upgradeToTutor(Long id){
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalStateException("User with id " + id + " not found"));
        int rows_affected = userRepository.setIsTutor(id, 1, UserRole.TUTOR);
        if (rows_affected == 0) throw new IllegalStateException("Failed to upgrade user to tutor");
        entityManager.refresh(user);
        return user;
    }

    public void deleteUser(Long id){
        // Delete all confirmation tokens
        confirmationTokenService.deleteTokensByUserID(id);
        // Delete session tokens
        sessionTokenService.deleteAllSessionTokensForUser(id);
        // Finally, delete the user
        userRepository.deleteById(id);
    }

    public ResponseEntity<User> getUser(Long id) {
        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    public ResponseEntity<User> getUser(String email) {
        return userRepository.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    public ResponseEntity<List<User>> getUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }
}
