package com.heben.zen.login;

import com.heben.zen.login.session_token.ContinueSessionRequest;
import com.heben.zen.login.session_token.SessionToken;
import com.heben.zen.login.session_token.SessionTokenService;
import com.heben.zen.security.Response;
import com.heben.zen.customer.CustomerService;
import com.heben.zen.tutor.TutorService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
@Service
public abstract class LogInService {

}
