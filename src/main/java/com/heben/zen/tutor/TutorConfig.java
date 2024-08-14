package com.heben.zen.tutor;

import com.heben.zen.user.UserRole;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.List;

@Configuration
@Profile("dev")
public class TutorConfig {
    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
    @Bean
    CommandLineRunner addingTutors(TutorRepository repository) {
        return args -> {
            Tutor tutor1 = new Tutor(
                    "Richard",
                    "Smith",
                    "12412412421",
                    "mail2@example.com",
                    bCryptPasswordEncoder.encode("password"),
                    LocalDate.of(1990, 10, 5),
                    "I am a math tutor",
                    List.of(),
                    UserRole.TUTOR
            );
            tutor1.setEnabled(true);
            repository.save(tutor1);
        };
    }
}
