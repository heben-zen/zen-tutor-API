package com.heben.zen.student;

import com.heben.zen.login.LogInRequest;
import com.heben.zen.registration.StudentRegistrationRequest;
import com.heben.zen.security.Response;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/users")
public class StudentController {
    private final StudentService studentService;
    public StudentController(StudentService studentService){
        this.studentService = studentService;
    }

    @GetMapping
    public List<Student> getUsers(){
        return studentService.getUsers();
    }

    @PostMapping("/register")
    public Response registerUser(@RequestBody StudentRegistrationRequest request){
        return studentService.registerStudent(request);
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
