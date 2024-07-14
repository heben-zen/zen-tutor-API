package com.heben.zen.login;

import com.heben.zen.login.session_token.ContinueSessionRequest;
import com.heben.zen.login.session_token.SessionToken;
import com.heben.zen.security.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public interface LogInController {
    @PostMapping
    public ResponseEntity<String> logIn(@RequestBody LogInRequest request) throws IllegalAccessException;

    // TODO: Implement cookie login authentication
//    @PutMapping
//    public Response continueLogin(@RequestBody ContinueSessionRequest request){
//        return logInService.validateSession(request);
//    }
}
