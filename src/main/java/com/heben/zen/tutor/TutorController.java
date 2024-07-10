package com.heben.zen.tutor;

import com.heben.zen.login.LogInController;
import com.heben.zen.login.LogInRequest;
import com.heben.zen.login.LogInResponse;
import com.heben.zen.security.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
@RestController
@RequestMapping("api/v1/tutors")
public class TutorController implements LogInController{
    private final TutorService tutorService;
    private final TutorRegistrationService tutorRegistrationService;
    private final TutorLoginService tutorLogInService;

    public TutorController(TutorService tutorService, TutorLoginService tutorLogInService, TutorRegistrationService tutorRegistrationService){
        this.tutorService = tutorService;
        this.tutorLogInService = tutorLogInService;
        this.tutorRegistrationService = tutorRegistrationService;

    }

    @GetMapping
    public List<Tutor> getTutors(){
        return tutorService.getTutors();
    }

    @PostMapping("/login")
    public LogInResponse logIn(LogInRequest request) throws IllegalAccessException {
        try {
            return tutorLogInService.logInTutor(request);
        } catch (IllegalAccessException e) {
            return new LogInResponse((short) 401, "Login failed", e.toString(), false, null);
        }
    }

    @DeleteMapping("/logout")
    public Response logOut(@RequestParam String username, @RequestParam String token){
        return tutorLogInService.logOut(username, token);
    }

    @PostMapping(path = "/register", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ResponseEntity<String> registerNewTutor(@RequestPart("tutor") Tutor tutor, @RequestPart("profile_picture") MultipartFile profile_picture) throws IOException {
        if (profile_picture.isEmpty()) tutorRegistrationService.registerTutor(tutor);
        else tutorRegistrationService.registerTutor(tutor, profile_picture);
        return new ResponseEntity<String>("All good", HttpStatus.OK);
//        return new ResponseEntity("All good", HttpStatus.OK);
    }

    @GetMapping("/register/confirm")
    public String confirmRegistrationToken(@RequestParam String token) {
        return tutorRegistrationService.confirmRegistrationToken(token);
    }

    @DeleteMapping(path = "{tutorId}")
    public void deleteTutor(@PathVariable("tutorId") Long tutorId){
        tutorService.deleteTutor(tutorId);
    }

    @PutMapping(path = "{tutorId}")
    public void updateTutor(
            @PathVariable("tutorId") Long tutorId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String surname,
            @RequestParam(required = false) String phone_number,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) TutorRole tutorRole,
            @RequestParam(required = false) Boolean locked,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String bio,
            @RequestParam(required = false) List<String> subjects
    ){
        tutorService.updateTutor(tutorId, name, surname, phone_number, email, password, tutorRole, locked, enabled, bio, subjects);
    }
}
