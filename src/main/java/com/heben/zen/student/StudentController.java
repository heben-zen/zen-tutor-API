package com.heben.zen.student;

import com.heben.zen.login.LogInRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("students")
public class StudentController {
    private final StudentService studentService;
    public StudentController(StudentService studentService){
        this.studentService = studentService;
    }

    @GetMapping
    public List<Student> getUsers(){
        return studentService.getUsers();
    }

    @PostMapping(value = "/register", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE })
    public ResponseEntity registerUser(@RequestPart Student student, @RequestPart(required = false) MultipartFile profile_picture){
        String token;
        if (profile_picture == null) token = studentService.registerStudent(student);
        else token = studentService.registerStudent(student, profile_picture);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/login")
    public ResponseEntity<String> logIn(@RequestBody(required = false) LogInRequest request) throws IllegalAccessException {
        String username, password, token;
        try {
            if (request == null) throw new IllegalArgumentException("Request body is required");
            if (request.getUsername() == null) throw new IllegalArgumentException("Username is required");
            username = request.getUsername();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        if (request.getToken() != null) {
            if (studentService.logInWithToken(username, request.getToken())) return ResponseEntity.ok().body("Logged in with token");
            else return ResponseEntity.badRequest().body("Invalid token");
        } else if (request.getPassword() != null){
            password = request.getPassword();
            try {
                token = studentService.logInWithCredentials(username, password);
                if (token != null) return ResponseEntity.ok().body(token);
                else return ResponseEntity.badRequest().body("Invalid credentials");
            } catch (IllegalAccessException e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        } else {
            return ResponseEntity.badRequest().body("Password or token is required");
        }

    }

//    @GetMapping("/register/confirm")
//    public ResponseEntity<String> confirmRegistrationToken(@RequestParam String token) {
//        String message;
//        try {
//            message = studentService.confirmRegistrationToken(token);
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//        return ResponseEntity.ok().body(message);
//    }

    @DeleteMapping(path = "{studentId}")
    public void deleteUser(@PathVariable("studentId") Long studentId) {
        studentService.deleteStudent(studentId);
    }

}
