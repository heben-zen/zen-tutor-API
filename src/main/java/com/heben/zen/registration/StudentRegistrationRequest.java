package com.heben.zen.registration;

import com.heben.zen.user.UserRole;

import java.time.LocalDate;

public class StudentRegistrationRequest extends RegistrationRequest{
    private final UserRole userRole = UserRole.USER;

    protected StudentRegistrationRequest(String name, String surname, String phone_number, String email, LocalDate birth_date, String password) {
        super(name, surname, phone_number, email, birth_date, password);
    }

    public UserRole getUserRole() {
        return userRole;
    }
}
