package com.heben.zen.student;

import com.heben.zen.user.UserRole;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.time.LocalDate;

@Configuration
@Profile("dev")
public class StudentConfig {

    @Bean
    CommandLineRunner addingCustomers(StudentRepository repository){
        final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        return args -> {
            Student Fred = new Student(
                    "Fred",
                    "Dom",
                    "9025492709",
                    "lucio@zentutor.ca",
                    LocalDate.of(1990, 10, 5),
                    bCryptPasswordEncoder.encode("password"),
                    UserRole.STUDENT
            );
            Fred.setEnabled(true);
            repository.save(Fred);
        };

    }
}
