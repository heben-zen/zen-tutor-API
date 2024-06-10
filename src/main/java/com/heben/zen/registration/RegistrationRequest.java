package com.heben.zen.registration;

import com.heben.zen.customer.CustomerRole;

import java.time.LocalDate;

public abstract class RegistrationRequest {
    private final String name;
    private final String surname;
    private final String phone_number;
    private final String email;
    private final LocalDate birth_date;
    private final String password;
//    private final CustomerRole userRole = CustomerRole.USER;

    protected RegistrationRequest(String name, String surname, String phone_number, String email, LocalDate birth_date, String password){
        this.name = name;
        this.surname = surname;
        this.phone_number = phone_number;
        this.email = email;
        this.birth_date = birth_date;
        this.password = password;
    }
    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getBirth_date() {
        return birth_date;
    }

    public String getPassword() {
        return password;
    }

}
