package com.heben.zen.tutor;

import com.heben.zen.fileserver.Uploads;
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
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class TutorRegistrationService implements RegistrationService {
    private final TutorService tutorService;
    private final EmailValidator emailValidator;
    private final ConfirmationTokenService confirmationTokenService;
    private final EmailSender emailSender;
    private final EmailService emailService;
    private final Uploads uploads;
    private final TutorRepository tutorRepository;

    public TutorRegistrationService(EmailValidator emailValidator,
                                    ConfirmationTokenService confirmationTokenService,
                                    EmailSender emailSender,
                                    EmailService emailService, TutorService tutorService,
                                    Uploads uploads,
                                    TutorRepository tutorRepository) {
        this.emailValidator = emailValidator;
        this.confirmationTokenService = confirmationTokenService;
        this.emailSender = emailSender;
        this.emailService = emailService;
        this.tutorService = tutorService;
        this.uploads = uploads;
        this.tutorRepository = tutorRepository;
    }

    // No profile picture
    public String registerTutor(Tutor tutor) {
        String homeURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        boolean valid_email = emailValidator.test(tutor.getEmail());
        if (!valid_email) throw new IllegalArgumentException("email not valid");
        String token = tutorService.addNewTutor(tutor);
        String link = homeURL + "/registration/confirm-tutor?token=" + token;
        emailSender.send("Confirm your Zen account as a Tutor!",
                tutor.getEmail(),
                emailService.buildRegistrationConfirmationEmail(tutor.getName(),
                        link));
        return token;
    }

    // With profile picture
    public String registerTutor(Tutor tutor, MultipartFile profile_picture) throws IOException {
        // Get the original file name
        String newFileName = String.format("%s-%s-%s",tutor.getName(), LocalDate.now(), profile_picture.getOriginalFilename());
        tutor.setProfile_picture_name(newFileName);
        String token = null;
        try {
             token = this.registerTutor(tutor);
            uploads.uploadProfilePicture(profile_picture, newFileName);
        } catch (IOException e) {
            // Set no profile picture
            tutorRepository.updateProfilePicture(tutor.getEmail(), null);
        } catch (Exception e) {
               tutorService.deleteTutor(tutor.getId());
               uploads.deleteProfilePicture(newFileName);
        }
        return token;
    }

    @Override
    @Transactional
    public ResponseEntity<Tutor> confirmRegistrationToken(String token){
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
        return ResponseEntity.ok(confirmationToken.getTutor());
    }
}
