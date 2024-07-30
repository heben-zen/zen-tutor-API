package com.heben.zen.student;

import com.heben.zen.email.EmailSender;
import com.heben.zen.email.EmailService;
import com.heben.zen.email.EmailValidator;
import com.heben.zen.fileserver.Uploads;
import com.heben.zen.login.session_token.SessionToken;
import com.heben.zen.login.session_token.SessionTokenService;
import com.heben.zen.registration.token.ConfirmationToken;
import com.heben.zen.registration.token.ConfirmationTokenService;
import com.heben.zen.user.User;
import com.heben.zen.user.UserRepository;
import com.heben.zen.user.UserRole;
import com.heben.zen.user.UserService;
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
public class StudentService implements UserDetailsService {
    private final static String USER_NOT_FOUND_MSG = "User with %s %s not found.";
    private final StudentRepository studentRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final ConfirmationTokenService confirmationTokenService;
    private final EmailValidator emailValidator;
    private final EmailSender emailSender;
    private final EmailService emailService;
    private final SessionTokenService sessionTokenService;
    private final Uploads uploads;
    private final UserRepository userRepository;
    private final UserService userService;

    @Autowired
    public StudentService(StudentRepository studentRepository, BCryptPasswordEncoder bCryptPasswordEncoder, ConfirmationTokenService confirmationTokenService, EmailValidator emailValidator, EmailSender emailSender, EmailService emailService, SessionTokenService sessionTokenService, Uploads uploads, UserRepository userRepository, UserService userService){
        this.studentRepository = studentRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.confirmationTokenService = confirmationTokenService;
        this.emailValidator = emailValidator;
        this.emailSender = emailSender;
        this.emailService = emailService;
        this.sessionTokenService = sessionTokenService;
        this.uploads = uploads;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    public List<Student> getUsers(){
        return studentRepository.findAll();
    }

    public ConfirmationToken addNewStudent(Student student) {
        Optional<User> userOptional = userRepository.findByEmail(student.getEmail());
        if (userOptional.isPresent()) { // If user already exists
            User user = userOptional.get();
            if (user.isEnabled()) throw new IllegalStateException("Email already taken");
            // If user is not enabled, delete the user and create a new one
            userService.deleteUser(user.getId());

        }
        String encoded_password = bCryptPasswordEncoder.encode(student.getPassword());
        student.setPassword(encoded_password);
        student.setCreation_date(new Date());
        student.setLast_update(new Date());
        student.setUserRole(UserRole.STUDENT);
        studentRepository.save(student);
        String token = UUID.randomUUID().toString();
        ConfirmationToken confirmationToken = new ConfirmationToken(
                token,
                LocalDateTime.now(),
                LocalDateTime.now().plusMinutes(30),
                student,
                UserRole.STUDENT
        );
        confirmationTokenService.saveConfirmationToken(confirmationToken);
        return confirmationToken;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return studentRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(String.format(USER_NOT_FOUND_MSG, "us", email)));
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
            if (studentRepository.findByEmail(email).isPresent()) {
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
        return studentRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(String.format(USER_NOT_FOUND_MSG, "us", email)));
    }

    public void deleteStudent(Long studentId) {
        boolean exists = studentRepository.existsById(studentId);
        if (!exists) throw new IllegalStateException("Student with id " + studentId + " does not exists");
        studentRepository.deleteById(studentId);
    }
}
