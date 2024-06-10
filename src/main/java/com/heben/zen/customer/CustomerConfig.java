package com.heben.zen.customer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class CustomerConfig {

    @Bean
    CommandLineRunner addingCustomers(CustomerRepository repository){
        return args -> {
            Customer Fred = new Customer(
                    "Fred",
                    "Random",
                    "65465161",
                    "a.lucio@zentutor.ca",
                    LocalDate.of(1990, 10, 5),
                    "123",
                    CustomerRole.USER
            );
            Customer Pancho = new Customer(
                    "John",
                    "Doe",
                    "12412412421",
                    "lol@email.com",
                    LocalDate.of(2005, 2, 25),
                    "test2022",
                    CustomerRole.USER
            );
            repository.saveAll(List.of(Fred, Pancho));
        };

    }
}
