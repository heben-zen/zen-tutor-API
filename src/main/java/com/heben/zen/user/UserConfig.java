package com.heben.zen.user;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.time.LocalDate;

@Configuration
public class UserConfig {

    @Bean
    CommandLineRunner addingCustomers(UserRepository repository){
        final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        return args -> {
            User Fred = new User(
                    "Fred",
                    "Dom",
                    "9025492709",
                    "a.lucio@zentutor.ca",
                    LocalDate.of(1990, 10, 5),
                    bCryptPasswordEncoder.encode("password"),
                    UserRole.USER,
                    true
            );
            repository.save(Fred);
        };

    }
}
