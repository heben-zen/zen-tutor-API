package com.heben.zen.customer;

import com.heben.zen.registration.token.ConfirmationToken;
import com.heben.zen.registration.token.ConfirmationTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class CustomerService implements UserDetailsService {
    private final static String USER_NOT_FOUND_MSG = "User with %s %s not found.";
    private final CustomerRepository customerRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final ConfirmationTokenService confirmationTokenService;

    @Autowired
    public CustomerService(CustomerRepository customerRepository, BCryptPasswordEncoder bCryptPasswordEncoder, ConfirmationTokenService confirmationTokenService){
        this.customerRepository = customerRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.confirmationTokenService = confirmationTokenService;
    }

    public List<Customer> getUsers(){
        return customerRepository.findAll();
    }

    public String addNewCustomer(Customer customer) {
        Optional<Customer> userOptional = customerRepository.findUserByEmail(customer.getEmail());
        if (userOptional.isPresent()) {
            // TODO check if attributes are the same and
            // TODO if email not confirmed send again confirmation email.
            throw new IllegalStateException("Email taken");
        }
        String encoded_password = bCryptPasswordEncoder.encode(customer.getPassword());
        customer.setPassword(encoded_password);
        customer.setCreation_date(new Date());
        customer.setLast_update(new Date());
        customerRepository.save(customer);
        String token = UUID.randomUUID().toString();
        ConfirmationToken confirmationToken = new ConfirmationToken(
                token,
                LocalDateTime.now(),
                LocalDateTime.now().plusMinutes(30),
                customer
        );
        confirmationTokenService.saveConfirmationToken(confirmationToken);
        return  token;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return customerRepository.findUserByEmail(email).orElseThrow(() -> new UsernameNotFoundException(String.format(USER_NOT_FOUND_MSG, "us", email)));
    }

    public int enableUser(String email){
        return customerRepository.enableUser(email);
    }
}
