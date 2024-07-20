package com.heben.zen.student;

import com.heben.zen.email.EmailSender;
import com.heben.zen.email.EmailService;
import com.heben.zen.email.EmailValidator;
import com.heben.zen.fileserver.Uploads;
import com.heben.zen.login.session_token.SessionToken;
import com.heben.zen.login.session_token.SessionTokenService;
import com.heben.zen.registration.RegistrationService;
import com.heben.zen.registration.token.ConfirmationToken;
import com.heben.zen.registration.token.ConfirmationTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.time.LocalDate;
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
    private final EmailValidator emailValidator;
    private final EmailSender emailSender;
    private final EmailService emailService;
    private final SessionTokenService sessionTokenService;
    private final Uploads uploads;
    @Autowired
    public StudentService(StudentRepository studentRepository, BCryptPasswordEncoder bCryptPasswordEncoder, ConfirmationTokenService confirmationTokenService, EmailValidator emailValidator, EmailSender emailSender, EmailService emailService, SessionTokenService sessionTokenService, Uploads uploads){
        this.studentRepository = studentRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.confirmationTokenService = confirmationTokenService;
        this.emailValidator = emailValidator;
        this.emailSender = emailSender;
        this.emailService = emailService;
        this.sessionTokenService = sessionTokenService;
        this.uploads = uploads;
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


    public String registerStudent(Student student){
        String homeURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        boolean valid_email = emailValidator.test(student.getEmail());
        if (!valid_email) throw new IllegalArgumentException("Invalid Email");
        String token = addNewStudent(student);
        String confirmation_link = homeURL + "/students/register/confirm?token=" + token;
        emailSender.send("Confirm your Zen account as a Student!",
                student.getEmail(),
                emailService.buildRegistrationConfirmationEmail(student.getName(),
                        confirmation_link));
        return token;
    }

    public String registerStudent(Student student, MultipartFile profile_picture){
        // Get the original file name
        String newFileName = String.format("%s-%s-%s", student.getName(), LocalDate.now(), profile_picture.getOriginalFilename());
        student.setProfilePicture_name(newFileName);
        String token = null;
        try {
            token = this.registerStudent(student);
            uploads.uploadProfilePicture(profile_picture, newFileName);
        } catch (IOException e) {
            // Set no profile picture
            updateStudent(student.getId(), null, null, null, null, null, null, null, null);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        return token;
    }

    public void updateStudent(Long studentId, String name, String surname, String phone_number, String email, String password, Boolean locked, Boolean enabled, String profilePicture_name){
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalStateException("Student with id " + studentId + " does not exists"));
        if (name != null && name.length() > 0 && !student.getName().equals(name)) {
            student.setName(name);
        }
        if (surname != null && surname.length() > 0 && !student.getSurname().equals(surname)) {
            student.setSurname(surname);
        }
        if (phone_number != null && phone_number.length() > 0 && !student.getPhone_number().equals(phone_number)) {
            student.setPhone_number(phone_number);
        }
        if (email != null && email.length() > 0 && !student.getEmail().equals(email)) {
            if (studentRepository.findStudentByEmail(email).isPresent()) {
                throw new IllegalStateException("Email taken");
            }
            student.setEmail(email);
        }
        if (password != null && password.length() > 0 && !student.getPassword().equals(password)) {
            String encoded_password = bCryptPasswordEncoder.encode(password);
            student.setPassword(encoded_password);
        }
        if (locked != null && !student.isLocked().equals(locked)) {
            student.setLocked(locked);
        }
        if (enabled != null && student.isEnabled() != (enabled)) {
            student.setEnabled(enabled);
        }
        if (profilePicture_name != null){
            student.setProfilePicture_name(profilePicture_name);
        }
        studentRepository.save(student);
    }

    public int enableUser(String email){
        return studentRepository.enableUser(email);
    }

    public String logInWithCredentials(String username, String password) throws IllegalAccessException {
        UserDetails userDetails;
        try {
            userDetails = this.loadUserByUsername(username);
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
                long studentID = this.getStudent(username).getId();
                return sessionTokenService.generateNewStudentToken(studentID).getToken();
            } else {
                throw new IllegalAccessException("Wrong password.");
            }
        }
    }

    public boolean logInWithToken(String username, String token) throws IllegalAccessException {
        SessionToken sessionToken = sessionTokenService.findStudentSessionToken(username, token)
                .orElseThrow(() -> new IllegalAccessException("Session token doesn't exist"));
        return true;
    }

    private Student getStudent(String email) {
        return studentRepository.findStudentByEmail(email).orElseThrow(() -> new UsernameNotFoundException(String.format(USER_NOT_FOUND_MSG, "us", email)));
    }

    public void deleteStudent(Long studentId) {
        boolean exists = studentRepository.existsById(studentId);
        if (!exists) throw new IllegalStateException("Student with id " + studentId + " does not exists");
        studentRepository.deleteById(studentId);
    }
}
