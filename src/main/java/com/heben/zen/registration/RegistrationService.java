package com.heben.zen.registration;

import com.heben.zen.email.EmailService;
import com.heben.zen.email.EmailValidator;
import com.heben.zen.fileserver.Uploads;
import com.heben.zen.registration.token.ConfirmationToken;
import com.heben.zen.registration.token.ConfirmationTokenService;
import com.heben.zen.student.Student;
import com.heben.zen.student.StudentService;
import com.heben.zen.tutor.Tutor;
import com.heben.zen.tutor.TutorService;
import com.heben.zen.tutor.subject.Subject;
import com.heben.zen.tutor.subject.SubjectService;
import com.heben.zen.user.User;
import com.heben.zen.user.UserRole;
import com.heben.zen.user.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RegistrationService{
    private final EmailValidator emailValidator;
    private final StudentService studentService;
    private final ConfirmationTokenService confirmationTokenService;
    private final UserService userService;
    private final Uploads uploads;
    private final SubjectService subjectService;
    private final TutorService tutorService;
    private final EmailService emailService;
    private final String studentConfirmationLinkPath = "/#/student/login";
    private String tutorConfirmationLinkPath = "/#/tutor/login";
    @Value("${zen.tutor.frontend.url}")
    private String websiteURL;

    public RegistrationService(EmailValidator emailValidator, StudentService studentService, ConfirmationTokenService confirmationTokenService, UserService userService, Uploads uploads, SubjectService subjectService, TutorService tutorService, EmailService emailService) {
        this.emailValidator = emailValidator;
        this.studentService = studentService;
        this.confirmationTokenService = confirmationTokenService;
        this.userService = userService;
        this.uploads = uploads;
        this.subjectService = subjectService;
        this.tutorService = tutorService;
        this.emailService = emailService;
    }

    // Student registration
    ResponseEntity<Student> register(Student student){
        // Basic email validation
        boolean valid_email = emailValidator.test(student.getEmail());
        if (!valid_email) throw new IllegalArgumentException("Invalid Email");
        // Create a new student
        ConfirmationToken token = studentService.addNewStudent(student);
        // Send email confirmation
        sendRegistrationConfirmationEmail(student, token);
        return ResponseEntity.ok().body(student);
    }

    public ResponseEntity<Student> register(Student student, MultipartFile profile_picture) throws IOException{
        // Get the original file name
        String newFileName = String.format("%s-%s", student.getEmail(), profile_picture.getOriginalFilename());
        student.setProfilePicture_name(newFileName);
        try {
            this.register(student);
            uploads.uploadProfilePicture(profile_picture, newFileName);
        } catch (IOException e) {
            // Set no profile picture
            studentService.updateStudent(student.getId(), null, null, null, null, null, null, null, null);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        return ResponseEntity.ok().body(student);
    }

    // Tutor registration
    public ResponseEntity<Tutor> register(Tutor tutor, List<String> subjectNames) {
        // Basic email validation
        boolean valid_email = emailValidator.test(tutor.getEmail());
        if (!valid_email) throw new IllegalArgumentException("email not valid");
        // Set the subjects
        try {
            List<Subject> subjects = subjectService.findSubjectsByNames(subjectNames);
            tutor.setSubjects(subjects);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid subjects");
        }
        ConfirmationToken token = tutorService.addNewTutor(tutor);
        sendRegistrationConfirmationEmail(tutor, token);
        return ResponseEntity.ok().body(tutor);
    }

    public ResponseEntity<Tutor> register(Tutor tutor, MultipartFile profile_picture, List<String> subjectNames) throws IOException {
        // Get the original file name
        String newFileName = String.format("%s-%s",tutor.getEmail(), profile_picture.getOriginalFilename());
        tutor.setProfilePicture_name(newFileName);
        try {
            this.register(tutor, subjectNames);
            uploads.uploadProfilePicture(profile_picture, newFileName);
        } catch (IOException e) {
            // Set no profile picture
            tutorService.updateProfilePicture(tutor.getId(), null);
        } catch (Exception e) {
            if (tutor.getId() != null){
                uploads.deleteProfilePicture(newFileName);
                tutorService.deleteTutor(tutor.getId());
            }
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok().body(tutor);
    }
    ResponseEntity<String> resendRegistrationToken(String email){
        User user = userService.getUserByEmail(email);
        if (user.isEnabled() && user.getUserRole() == UserRole.TUTOR) return ResponseEntity.badRequest().body("User already enabled");
        // Find the non-confirmed token
        Optional<ConfirmationToken> token = confirmationTokenService.getLatestNotConfirmedTokenByUser(user.getId());
        if (token.isEmpty()){
            throw new IllegalStateException("No token to resend");
        }
        ConfirmationToken oldConfirmationToken = token.get();
        ConfirmationToken newConfirmationToken = confirmationTokenService.createNewToken(user, oldConfirmationToken.getTokenType());
        // Delete old token
        confirmationTokenService.deleteToken(oldConfirmationToken.getToken());
        sendRegistrationConfirmationEmail(user, newConfirmationToken);
        return ResponseEntity.ok().body(String.format("Confirmation link sent to %s", email));
    }

    private boolean sendRegistrationConfirmationEmail(User user, ConfirmationToken token){
        String subject;
        if (token.getTokenType() == UserRole.TUTOR){
            subject = "Confirm your Zen account as a Tutor!";
        } else {
            subject = "Confirm your Zen account as a Student!";
        }
        emailService.send(subject,
                user.getEmail(),
                emailService.buildRegistrationConfirmationEmail(user.getName(),
                        generateConfirmationLink(token)));
        return true;
    }

    private String generateConfirmationLink(ConfirmationToken token){
        String homeURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        String confirmationLinkPath = token.getTokenType() == UserRole.STUDENT ? studentConfirmationLinkPath : tutorConfirmationLinkPath;
        return String.format("%s%s?token=%s", websiteURL, confirmationLinkPath, token.getToken());
    }

    public ResponseEntity<User> confirmAccount(String token){
        // Fetch the token from DB
        ConfirmationToken confirmationToken = confirmationTokenService.getToken(token)
                .orElseThrow(()-> new IllegalArgumentException("Token not found"));
        if (confirmationToken.getConfirmedAt() != null) throw new IllegalStateException("Email already confirmed.");
        LocalDateTime expiredAt = confirmationToken.getExpiresAt();
        if (expiredAt.isBefore(LocalDateTime.now())){
            throw new IllegalStateException("Token expired. Please request a new one.");
        }
        User user = confirmationToken.getUser();
        if (!user.isEnabled()) userService.enableUser(confirmationToken.getUser().getEmail()); // If user is not enabled, enable them
        if (user.getUserRole() != UserRole.TUTOR && confirmationToken.getTokenType() == UserRole.TUTOR){
            userService.upgradeToTutor(user.getId());
        }
        confirmationTokenService.setConfirmedAt(token);
        return ResponseEntity.ok().body(confirmationToken.getUser());
    }
}
