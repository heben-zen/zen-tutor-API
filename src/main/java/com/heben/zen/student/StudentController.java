package com.heben.zen.student;

import com.heben.zen.login.LogInRequest;
import com.heben.zen.security.Response;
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
    public Response logInUser(@RequestBody LogInRequest request) {
        return studentService.logInUser(request);
    }

    @GetMapping("/register/confirm")
    public String confirmRegistrationToken(@RequestParam String token) {
        return studentService.confirmRegistrationToken(token);
    }

    @DeleteMapping(path = "{studentId}")
    public void deleteUser(@PathVariable("studentId") Long studentId) {
        studentService.deleteStudent(studentId);
    }

}
