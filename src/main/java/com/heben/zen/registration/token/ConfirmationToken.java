package com.heben.zen.registration.token;

import com.heben.zen.user.User;
import com.heben.zen.tutor.Tutor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ConfirmationToken {
    @Id
    @SequenceGenerator(
            name="user_sequence",
            sequenceName = "user_sequence",
            allocationSize = 1
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "user_sequence"
    )
    private Long id;
    @Column(nullable = false)
    private String token;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private  LocalDateTime expiresAt;
    private LocalDateTime confirmedAt;
    @ManyToOne(fetch = FetchType.LAZY) // LAZY tells hibernate to only fetch when using the related entity
    @JoinColumn(
            name = "user_id"
    )
    private User user;
    @ManyToOne(fetch = FetchType.LAZY) // LAZY tells hibernate to only fetch when using the related entity
    @JoinColumn(
            name = "tutor_id"
    )
    private Tutor tutor;
    public ConfirmationToken(String token, LocalDateTime createdAt, LocalDateTime expiresAt, User user) {
        this.token = token;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.user = user;
    }

    public ConfirmationToken(String token, LocalDateTime createdAt, LocalDateTime expiresAt, Tutor tutor) {
        this.token = token;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.tutor = tutor;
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
    public Tutor getTutor() {
        return tutor;
    }
}
