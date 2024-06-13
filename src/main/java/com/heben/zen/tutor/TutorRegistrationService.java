package com.heben.zen.tutor;

import com.heben.zen.registration.RegistrationService;
import com.heben.zen.registration.TutorRegistrationRequest;
import org.springframework.stereotype.Service;
import com.heben.zen.email.EmailSender;
import com.heben.zen.email.EmailService;
import com.heben.zen.registration.token.ConfirmationTokenService;
import com.heben.zen.registration.token.ConfirmationToken;
import com.heben.zen.email.EmailValidator;
import org.springframework.transaction.annotation.Transactional;
import com.heben.zen.security.Response;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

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

    public Response registerTutor(TutorRegistrationRequest request) {
        String homeURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        boolean valid_email = emailValidator.test(request.getEmail());
        if (!valid_email) throw new IllegalArgumentException("email not valid");
        String token = tutorService.addNewTutor(new Tutor(
                request.getName(),
                request.getSurname(),
                request.getPhone_number(),
                request.getEmail(),
                request.getPassword(),
                request.getBirth_date(),
                request.getUserRole()
        ));
        String link = homeURL + "/api/v1/tutors/register/confirm?token=" + token;
        emailSender.send("Confirm your Zen account as a tutor",
                request.getEmail(),
                emailService.buildRegistrationConfirmationEmail(request.getName(),
                        link));
        return new Response((short) 200, null, "Success", true);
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
