package com.heben.zen.tutor;

import com.heben.zen.login.LogInController;
import com.heben.zen.login.LogInRequest;
import com.heben.zen.login.session_token.SessionToken;
import com.heben.zen.security.Response;
import com.heben.zen.user.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/tutors")
public class TutorController implements LogInController{
    private final TutorService tutorService;
    private final TutorLoginService tutorLogInService;

    public TutorController(TutorService tutorService, TutorLoginService tutorLogInService){
        this.tutorService = tutorService;
        this.tutorLogInService = tutorLogInService;
    }

    @GetMapping
    public List<Tutor> getTutors(){
        return tutorService.getTutors();
    }

    @PostMapping(value = "/login", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> logIn(@RequestBody(required=false) LogInRequest request) throws IllegalAccessException {
        try {
            if (request.getUsername() == null) throw new IllegalAccessException("Request requires a username");
            if (request.getToken() != null && tutorLogInService.tokenLogIn(request.getUsername(), request.getToken())) {
                return new ResponseEntity<String>(request.getToken(), HttpStatus.OK);
            }
            if (request.getPassword() != null) {
                SessionToken token = tutorLogInService.credentialsLogIn(request.getUsername(), request.getPassword());
                return new ResponseEntity<String>(token.getToken(), HttpStatus.OK);
            }
        } catch (IllegalAccessException e) {
            return new ResponseEntity<String>(e.getMessage(), HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            return new ResponseEntity<String>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return null; // This should never be reached
    }

    @DeleteMapping("/logout")
    public Response logOut(@RequestParam String username, @RequestParam String token){
        return tutorLogInService.logOut(username, token);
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
            @RequestParam(required = false) UserRole userRole,
            @RequestParam(required = false) Boolean locked,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String bio,
            @RequestParam(required = false) List<String> subjects
    ){
        tutorService.updateTutor(tutorId, name, surname, phone_number, email, password, userRole, locked, enabled, bio, subjects);
    }
}
