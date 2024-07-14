package com.heben.zen.login.session_token;

import javax.persistence.*;
import java.util.Date;

@Entity
public class SessionToken {
    @Id
    @SequenceGenerator(
            name="session_token_sequence",
            sequenceName = "session_token_sequence",
            allocationSize = 1
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "session_token_sequence"
    )
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "tutor_id", nullable = true)
    private final Long tutor_id;
    @Column(name = "student_id", nullable = true)
    private final Long student_id;
    private final String token;
    private Date expiryDate;
    @Transient
    private final int expiryTime = 1000 * 60 * 60 * 24; // Expire after 24 hours

    public SessionToken(Long tutor_id, Long student_id, String token) {
        this.tutor_id = tutor_id;
        this.student_id = student_id;
        this.token = token;
        expiryDate = new Date(System.currentTimeMillis() + expiryTime);
    }

    public SessionToken() {
        this.tutor_id = null;
        this.student_id = null;
        this.token = null;

    }

    public Long getUserID() {
        return tutor_id != null ? tutor_id : student_id;
    }

    public String getToken() {
        return token;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTutor_id() {
        return tutor_id;
    }

    public Long getStudent_id() {
        return student_id;
    }

    public boolean isExpired() {
        return new Date().after(expiryDate);
    }

    public void resetExpiryDate() {
        expiryDate = new Date(System.currentTimeMillis() + expiryTime);
    }
}
