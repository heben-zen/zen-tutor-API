package com.heben.zen.student;

import com.heben.zen.email.EmailSender;
import com.heben.zen.email.EmailService;
import com.heben.zen.email.EmailValidator;
import com.heben.zen.login.LogInRequest;
import com.heben.zen.login.LogInResponse;
import com.heben.zen.login.session_token.SessionTokenService;
import com.heben.zen.registration.RegistrationService;
import com.heben.zen.registration.StudentRegistrationRequest;
import com.heben.zen.registration.token.ConfirmationToken;
import com.heben.zen.registration.token.ConfirmationTokenService;
import com.heben.zen.security.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class StudentService implements UserDetailsService, RegistrationService {
    private final static String USER_NOT_FOUND_MSG = "User with %s %s not found.";
    private final StudentRepository studentRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final ConfirmationTokenService confirmationTokenService;
    private EmailValidator emailValidator;
    private EmailSender emailSender;
    private EmailService emailService;
    private SessionTokenService sessionTokenService;
    @Autowired
    public StudentService(StudentRepository studentRepository, BCryptPasswordEncoder bCryptPasswordEncoder, ConfirmationTokenService confirmationTokenService, EmailValidator emailValidator, EmailSender emailSender, EmailService emailService, SessionTokenService sessionTokenService){
        this.studentRepository = studentRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.confirmationTokenService = confirmationTokenService;
        this.emailValidator = emailValidator;
        this.emailSender = emailSender;
        this.emailService = emailService;
        this.sessionTokenService = sessionTokenService;
    }

    public List<Student> getUsers(){
        return studentRepository.findAll();
    }

    private String addNewStudent(Student student) {
        Optional<Student> userOptional = studentRepository.findStudentByEmail(student.getEmail());
        if (userOptional.isPresent()) {
            // TODO check if attributes are the same and
            // TODO if email not confirmed send again confirmation email.
            throw new IllegalStateException("Email taken");
        }
        String encoded_password = bCryptPasswordEncoder.encode(student.getPassword());
        student.setPassword(encoded_password);
        student.setCreation_date(new Date());
        student.setLast_update(new Date());
        studentRepository.save(student);
        String token = UUID.randomUUID().toString();
        ConfirmationToken confirmationToken = new ConfirmationToken(
                token,
                LocalDateTime.now(),
                LocalDateTime.now().plusMinutes(30),
                student
        );
        confirmationTokenService.saveConfirmationToken(confirmationToken);
        return  token;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return studentRepository.findStudentByEmail(email).orElseThrow(() -> new UsernameNotFoundException(String.format(USER_NOT_FOUND_MSG, "us", email)));
    }

    @Override
    @Transactional
    public String confirmRegistrationToken(String token) {
        ConfirmationToken confirmationToken = confirmationTokenService.getToken(token)
                .orElseThrow(()-> new IllegalArgumentException("Token not found"));
        if (confirmationToken.getConfirmedAt() != null) throw new IllegalStateException("Email already confirmed.");
        LocalDateTime expiredAt = confirmationToken.getExpiresAt();
        if (expiredAt.isBefore(LocalDateTime.now())){
            throw new IllegalStateException("token expired");
        }
        confirmationTokenService.setConfirmedAt(token);
        enableTutor(confirmationToken.getUser().getEmail());
        /* TODO: Improve response
        - Message
        - Error
        - Success
        - Status
         */
        return "Email confirmed!";

    }

    private void enableTutor(String email) {
        studentRepository.enableUser(email);
    }


    public Response registerStudent(StudentRegistrationRequest request){
        String homeURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        boolean valid_email = emailValidator.test(request.getEmail());
        if (!valid_email) throw new IllegalArgumentException("Invalid Email");
        String token = addNewStudent(new Student(
                request.getName(),
                request.getSurname(),
                request.getPhone_number(),
                request.getEmail(),
                request.getBirth_date(),
                request.getPassword(),
                request.getUserRole()
        ));
        String confirmation_link = homeURL + "/api/v1/users/register/confirm?token=" + token;
        emailSender.send("Confirm your Zen account as a Student!",
                request.getEmail(),
                emailService.buildRegistrationConfirmationEmail(request.getName(),
                        confirmation_link));
        return new Response((short) 200, null, "Success", true);
    }

    private int enableUser(String email){
        return studentRepository.enableUser(email);
    }

    public Response logInUser(LogInRequest request) {
        String email = request.getUsername();
        String password = request.getPassword();
        UserDetails userDetails;
        try {
            userDetails = loadUserByUsername(email);
        } catch (UsernameNotFoundException e){
            throw new IllegalStateException("Account not found. Verify email");
        }
        if (!(userDetails.isEnabled())){
            throw new IllegalStateException("Account is disabled. Confirm registration is needed.");
        } else if (!userDetails.isAccountNonLocked()) {
            throw new IllegalStateException("Account is locked");
        } else if (!userDetails.isAccountNonExpired()) {
            throw  new IllegalStateException("Account is expired.");
        } else if (!bCryptPasswordEncoder.matches(password, userDetails.getPassword())) {
            throw new IllegalStateException("Incorrect password");
        }
        long studentID = studentRepository.findStudentByEmail(email).get().getId();
        return new LogInResponse((short) 200, null, "Success", true, sessionTokenService.generateNewStudentToken(studentID));
    }

    public void deleteStudent(Long studentId) {
        boolean exists = studentRepository.existsById(studentId);
        if (!exists) throw new IllegalStateException("Student with id " + studentId + " does not exists");
        studentRepository.deleteById(studentId);
    }
}
