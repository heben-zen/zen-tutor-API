package com.heben.zen.tutor.subject;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
public class SubjectConfig
{
    @Bean
    CommandLineRunner addingSubjects(SubjectRepository repository) {
        return args -> {
            Subject subject1 = new Subject("Math");
            Subject subject2 = new Subject("Physics");
            Subject subject3 = new Subject("Computer Science");
            repository.save(subject1);
            repository.save(subject2);
            repository.save(subject3);
        };
    }
}
