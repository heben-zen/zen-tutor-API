package com.heben.zen.tutor;

import com.heben.zen.registration.RegistrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.heben.zen.email.EmailSender;
import com.heben.zen.email.EmailService;
import com.heben.zen.registration.token.ConfirmationTokenService;
import com.heben.zen.registration.token.ConfirmationToken;
import com.heben.zen.email.EmailValidator;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Service
public class TutorRegistrationService implements RegistrationService {
    private final TutorService tutorService;
    private final EmailValidator emailValidator;
    private final ConfirmationTokenService confirmationTokenService;
    private final EmailSender emailSender;
    private final EmailService emailService;

    public TutorRegistrationService(EmailValidator emailValidator,
                                    ConfirmationTokenService confirmationTokenService,
                                    EmailSender emailSender,
                                    EmailService emailService, TutorService tutorService){
        this.emailValidator = emailValidator;
        this.confirmationTokenService = confirmationTokenService;
        this.emailSender = emailSender;
        this.emailService = emailService;
        this.tutorService = tutorService;
    }

    // No profile picture
    public ResponseEntity<String> registerTutor(Tutor tutor) {
        String homeURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        boolean valid_email = emailValidator.test(tutor.getEmail());
        if (!valid_email) throw new IllegalArgumentException("email not valid");
        String token = tutorService.addNewTutor(tutor);
        String link = homeURL + "/api/v1/tutors/register/confirm?token=" + token;
        emailSender.send("Confirm your Zen account as a tutor",
                tutor.getEmail(),
                emailService.buildRegistrationConfirmationEmail(tutor.getName(),
                        link));
        return ResponseEntity.ok().build();
    }

    // With profile picture
    public ResponseEntity<String> registerTutor(Tutor tutor, MultipartFile profile_picture) throws IOException {
        String homeURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        tutor.setProfile_picture_name(profile_picture.getOriginalFilename());
        // Get the original file name
        String originalFileName = profile_picture.getOriginalFilename();
        tutor.setProfile_picture_name(originalFileName);

        // Define the directory where the file will be saved
        String uploadDir = System.getProperty("user.dir") + "/uploads/";

        // Create the directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Define the path of the file
        Path filePath = Paths.get(uploadDir, originalFileName);

        // Save the file to the file system
        Files.write(filePath, profile_picture.getBytes());
        this.registerTutor(tutor);
        return ResponseEntity.ok().build();
    }

    @Override
    @Transactional
    public String confirmRegistrationToken(String token){
        ConfirmationToken confirmationToken = confirmationTokenService.getToken(token)
                .orElseThrow(()-> new IllegalArgumentException("Token not found"));
        if (confirmationToken.getConfirmedAt() != null) throw new IllegalStateException("Email already confirmed.");
        LocalDateTime expiredAt = confirmationToken.getExpiresAt();
        if (expiredAt.isBefore(LocalDateTime.now())){
            throw new IllegalStateException("token expired");
        }
        confirmationTokenService.setConfirmedAt(token);
        tutorService.enableTutor(confirmationToken.getTutor().getEmail());
        /* TODO: Improve response
        - Message
        - Error
        - Success
        - Status
         */
        return "Email confirmed";
    }
}
