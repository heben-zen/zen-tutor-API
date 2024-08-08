package com.heben.zen.student;
import com.heben.zen.user.User;
import com.heben.zen.user.UserRole;
import jakarta.persistence.*;
import java.time.LocalDate;

// Tutor Entity
@Entity
@DiscriminatorValue(value = "0")
public class Student extends User {

    public Student(String name, String surname, String phone_number, String email, LocalDate birth_date, String password, UserRole userRole) {
        super(name, surname, phone_number, email, birth_date, password, userRole);
    }

    public Student() {
        super();
    }


}
