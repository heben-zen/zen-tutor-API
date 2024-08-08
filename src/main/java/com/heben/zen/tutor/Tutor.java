package com.heben.zen.tutor;

import com.heben.zen.tutor.subject.Subject;
import com.heben.zen.user.User;
import com.heben.zen.user.UserRole;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@DiscriminatorValue(value = "1")
public class Tutor extends User {
    private String bio;
    @OneToMany
    private List<Subject> subjects;

    public Tutor(String name, String surname, String phone_number, String email, String password, LocalDate birth_date, String bio, List<Subject> subjects, UserRole userRole) {
        super(name, surname, phone_number, email, birth_date, password, userRole);
        this.bio = bio;
        this.subjects = subjects;
    }

    public Tutor() {

    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<Subject> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<Subject> subjects) {
        this.subjects = subjects;
    }
}
