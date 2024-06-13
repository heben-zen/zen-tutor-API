package com.heben.zen.tutor;

import com.heben.zen.login.LogInController;
import com.heben.zen.login.LogInRequest;
import com.heben.zen.login.LogInResponse;
import com.heben.zen.registration.TutorRegistrationRequest;
import com.heben.zen.security.Response;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "https://zentutor.ca")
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

    @PostMapping(path = "/register")
    public Response registerNewTutor(@RequestBody TutorRegistrationRequest request){
        return tutorRegistrationService.registerTutor(request);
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
            @RequestParam(required = false) List<String> subjects
    ){
        tutorService.updateTutor(tutorId, name, surname, phone_number, email, password, tutorRole, locked, enabled, subjects);
    }


}
