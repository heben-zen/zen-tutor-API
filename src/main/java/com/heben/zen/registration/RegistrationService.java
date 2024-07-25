package com.heben.zen.registration;

import org.springframework.http.ResponseEntity;

public interface RegistrationService {

//    Response registerTutor(RegistrationRequest request);

    ResponseEntity confirmRegistrationToken(String token);

}
