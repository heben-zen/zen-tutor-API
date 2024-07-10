package com.heben.zen.registration;

import com.heben.zen.student.StudentRole;

import java.time.LocalDate;

public class StudentRegistrationRequest extends RegistrationRequest{
    private final StudentRole studentRole = StudentRole.USER;

    protected StudentRegistrationRequest(String name, String surname, String phone_number, String email, LocalDate birth_date, String password) {
        super(name, surname, phone_number, email, birth_date, password);
    }

    public StudentRole getUserRole() {
        return studentRole;
    }
}
