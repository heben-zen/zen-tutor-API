package com.heben.zen.registration.token;

import com.heben.zen.customer.CustomerRole;
import com.heben.zen.registration.RegistrationRequest;

import java.time.LocalDate;

public class CustomerRegistrationRequest extends RegistrationRequest {
    private final CustomerRole userRole = CustomerRole.USER;
    public CustomerRegistrationRequest(String name, String surname, String phone_number, String email, LocalDate birth_date, String password) {
        super(name, surname, phone_number, email, birth_date, password);
    }
}
