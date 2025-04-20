package com.heben.zen.registration;

import com.heben.zen.registration.token.ConfirmationTokenService;
import com.heben.zen.student.Student;
import com.heben.zen.student.StudentService;
import com.heben.zen.tutor.Tutor;
import com.heben.zen.user.User;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController()
@RequestMapping("registration")
public class RegistrationController {
    private final RegistrationService registrationService;
    public RegistrationController(RegistrationService registrationService){
        this.registrationService = registrationService;
    }

    @PostMapping(value = "student", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<Student> registerStudent(@RequestPart(required = false) Student student, @RequestPart(required = false) MultipartFile profile_picture) {
        if (profile_picture != null) {
            try {
                return registrationService.register(student, profile_picture);
            } catch (IOException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        else return registrationService.register(student);
    }

    @PostMapping(value = "tutor", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<Tutor> registerTutor(@RequestPart Tutor tutor, @RequestPart(required=false) MultipartFile profile_picture, @RequestPart(value = "subjects", required = false) List<String> subjectsNames) {
        if (profile_picture != null) {
            try {
                return registrationService.register(tutor, profile_picture, subjectsNames);
            } catch (IOException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        else return registrationService.register(tutor, subjectsNames);
    }

    @PutMapping(value = "tutor", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<Tutor> upgradeToTutor(@RequestPart Tutor tutor, @RequestPart(required=false) MultipartFile profile_picture, @RequestPart(value = "subjects", required = false) List<String> subjectsNames) {
        if (profile_picture != null) {
            try {
                return registrationService.register(tutor, profile_picture, subjectsNames);
            } catch (IOException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        else return registrationService.register(tutor, subjectsNames);
    }

    @GetMapping("resend-confirmation")
    public ResponseEntity<String> resendConfirmationLink(@RequestParam String email) {
        try {
            registrationService.resendRegistrationToken(email);
            return ResponseEntity.ok().body("Confirmation link sent to your email");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("confirm-account")
    public ResponseEntity<User> confirmAccount(@RequestParam String token) {
        return registrationService.confirmAccount(token);
    }
}
