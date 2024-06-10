package com.heben.zen.registration;

import com.heben.zen.tutor.TutorRole;

import java.time.LocalDate;

public class TutorRegistrationRequest extends RegistrationRequest {
    private final TutorRole userRole = TutorRole.TUTOR;
    TutorRegistrationRequest(String name, String surname, String phone_number, String email, LocalDate birth_date, String password) {
        super(name, surname, phone_number, email, birth_date, password);
    }

    public TutorRole getUserRole() {
        return userRole;
    }
}
