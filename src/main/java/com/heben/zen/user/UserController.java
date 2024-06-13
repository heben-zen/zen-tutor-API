package com.heben.zen.user;

import com.heben.zen.login.LogInRequest;
import com.heben.zen.registration.StudentRegistrationRequest;
import com.heben.zen.security.Response;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService){
        this.userService = userService;
    }

    @GetMapping
    public List<User> getUsers(){
        return userService.getUsers();
    }

    @PostMapping("/register")
    public Response registerUser(@RequestBody StudentRegistrationRequest request){
        return userService.registerStudent(request);
    }

    @PostMapping("/login")
    public Response logInUser(@RequestBody LogInRequest request) {
        return userService.logInUser(request);
    }

    @GetMapping("/register/confirm")
    public String confirmRegistrationToken(@RequestParam String token) {
        return userService.confirmRegistrationToken(token);
    }

}
