package com.heben.zen.registration.token;

import com.heben.zen.user.User;
import com.heben.zen.user.UserRole;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ConfirmationTokenService {
    private final  ConfirmationTokenRepository confirmationTokenRepository;

    ConfirmationTokenService(ConfirmationTokenRepository confirmationTokenRepository){
        this.confirmationTokenRepository = confirmationTokenRepository;
    }

    public void saveConfirmationToken(ConfirmationToken confirmationToken){
        confirmationTokenRepository.save(confirmationToken);
    }

    public ConfirmationToken createNewToken(User user, UserRole tokenType){
        String token = UUID.randomUUID().toString();
        ConfirmationToken confirmationToken = new ConfirmationToken(
                token,
                LocalDateTime.now(),
                LocalDateTime.now().plusMinutes(30),
                user,
                tokenType
        );
        saveConfirmationToken(confirmationToken);
        return confirmationToken;
    }

    public Optional<ConfirmationToken> getToken(String token){
        return confirmationTokenRepository.findByToken(token);
    }
    public Optional<ConfirmationToken> getTokenByUserID(Long userID){
        return confirmationTokenRepository.findByUserID(userID);
    }

    public ResponseEntity<String> setConfirmedAt(String token){
        int affected_rows = confirmationTokenRepository.updateConfirmedAt(token, LocalDateTime.now());
        if(affected_rows > 0){
            return ResponseEntity.ok("Account confirmed successfully");
        } else {
            return ResponseEntity.badRequest().body("Invalid token");
        }
    }

    public void deleteTokensByUserID(Long tutorID) {
        confirmationTokenRepository.deleteByUserID(tutorID);
    }

    public List<ConfirmationToken> getAllTokensByUser(long userID) {
        return confirmationTokenRepository.findAllByUser(userID);
    }

    public Optional<ConfirmationToken> getLatestNotConfirmedTokenByUser(Long id) {
        return confirmationTokenRepository.findNotConfirmedByUserID(id);
    }

    public void deleteToken(String token) {
        confirmationTokenRepository.delete(confirmationTokenRepository.findByToken(token).get());
    }
}
