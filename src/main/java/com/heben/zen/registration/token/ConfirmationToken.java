package com.heben.zen.registration.token;

import com.heben.zen.user.User;
import com.heben.zen.user.UserRole;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ConfirmationToken {
    @Id
    @Column(nullable = false)
    private String token;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private  LocalDateTime expiresAt;
    private LocalDateTime confirmedAt;
    @ManyToOne(fetch = FetchType.EAGER) // LAZY tells hibernate to only fetch when using the related entity
    @JoinColumn(
            name = "user_id"
    )
    private User user;
    private UserRole tokenType;

    public ConfirmationToken(String token, LocalDateTime createdAt, LocalDateTime expiresAt, User user, UserRole tokenType) {
        this.token = token;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.user = user;
        this.tokenType = tokenType;
    }

    public ConfirmationToken() {

    }

    public String getToken() {
        return token;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public User getUser() {
        return user;
    }
    public UserRole getTokenType() {
        return tokenType;
    }
}
