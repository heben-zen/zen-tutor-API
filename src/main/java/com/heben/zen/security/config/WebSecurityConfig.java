package com.heben.zen.security.config;

import com.heben.zen.student.StudentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig{

    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final StudentService studentService;

    WebSecurityConfig(BCryptPasswordEncoder bCryptPasswordEncoder, StudentService studentService){
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.studentService = studentService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                        .authorizeHttpRequests((requests) -> requests
                                .requestMatchers("/tutors/**").permitAll()
                                .requestMatchers("/students/**").permitAll()
                                .requestMatchers("/uploads/**").permitAll()
                                .requestMatchers("/contact/**").permitAll()
                                .requestMatchers("/registration/**").permitAll()
                                .requestMatchers("/subjects/**").permitAll()
                                .requestMatchers("/users/**").permitAll()
                                .requestMatchers("/js/**").permitAll()
                                .requestMatchers("/css/**").permitAll()
                                .requestMatchers("/actuator/**").permitAll()
                                .anyRequest()
                                .authenticated())
                        .formLogin(withDefaults());
        return http.build();
    }

    @Bean
    public AuthenticationManager authManager(HttpSecurity http) throws Exception {
        // TODO: Add exception?
        AuthenticationManagerBuilder auth = http.getSharedObject(AuthenticationManagerBuilder.class);
        auth.authenticationProvider(daoAuthenticationProvider());
        return auth.build();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(){
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setPasswordEncoder(bCryptPasswordEncoder);
        provider.setUserDetailsService(studentService);
        return provider;
    }

}
