package com.heben.zen.tutor;
import com.heben.zen.login.session_token.SessionToken;
import com.heben.zen.login.session_token.SessionTokenService;
import com.heben.zen.security.Response;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TutorLoginService {
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final TutorService tutorService;
    private final SessionTokenService sessionTokenService;

    public TutorLoginService(BCryptPasswordEncoder bCryptPasswordEncoder, TutorService tutorService, SessionTokenService sessionTokenService) {
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.tutorService = tutorService;
        this.sessionTokenService = sessionTokenService;
    }

    public boolean tokenLogIn(String username, String token){
        Optional<SessionToken> sessionToken = sessionTokenService.findTutorSessionToken(username, token);
        if (sessionToken.isEmpty()){
            throw new IllegalArgumentException("Session token doesn't exist");
        }
        return true;
    }

    public Response logOut(String username, String token){

        try {
            sessionTokenService.deleteSessionToken(username, token);
        } catch (Exception e){
            return new Response((short) 400, null, e.toString(), false);
        }
        return new Response((short) 200, null, "Success", true);
    }

    @Transactional
    public SessionToken credentialsLogIn(String username, String password) throws IllegalAccessException {
        UserDetails userDetails;
        try {
            userDetails = tutorService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e){
            throw new IllegalAccessException("Account not found. Verify username");
        }
        if (!(userDetails.isEnabled())){
            throw new IllegalAccessException("Account is disabled. Confirm registration is needed.");
        } else if (!userDetails.isAccountNonLocked()) {
            throw new IllegalAccessException("Account is locked");
        } else if (!userDetails.isAccountNonExpired()) {
            throw  new IllegalAccessException("Account is expired.");
        } else {
            if (bCryptPasswordEncoder.matches(password, userDetails.getPassword())){
                long tutorID = tutorService.getTutor(username).getId();
                return sessionTokenService.generateNewTutorToken(tutorID);
            } else {
                throw new IllegalAccessException("Wrong password.");
            }
        }
    }
}
