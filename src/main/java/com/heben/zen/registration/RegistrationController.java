package com.heben.zen.registration;

import com.heben.zen.student.Student;
import com.heben.zen.student.StudentService;
import com.heben.zen.tutor.Tutor;
import com.heben.zen.tutor.TutorRegistrationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller()
@RequestMapping("registration")
public class RegistrationController {
    @Value("${zen.tutor.frontend.url}")
    private String websiteURL;
    private final StudentService studentService;
    private String studentPath = "/#/student/login?emailConfirmed=true";
    private String tutorPath = "/#/tutor/login?emailConfirmed=true";
    private final TutorRegistrationService tutorRegistrationService;
    public RegistrationController(StudentService studentService, TutorRegistrationService tutorRegistrationService){
        this.studentService = studentService;
        this.tutorRegistrationService = tutorRegistrationService;
    }

    @GetMapping("confirm-student")
    public String confirmStudentAccount(@RequestParam String token,  Model model) {
        Student student;
        try {
            student = studentService.confirmRegistrationToken(token).getBody();
        } catch (Exception e) {
            model.addAttribute("message", e.getMessage());
            return "error";
        }
        model.addAttribute("name", student.getName());
        model.addAttribute("surname", student.getSurname());
        model.addAttribute("success", true);
        model.addAttribute("message", "Account confirmed successfully");
        model.addAttribute("websiteURL", websiteURL);
        model.addAttribute("path", studentPath);
        return "confirm_account";
    }

    @GetMapping("confirm-tutor")
    public String confirmTutorAccount(@RequestParam String token,  Model model) {
        Tutor tutor;
        try {
            tutor = tutorRegistrationService.confirmRegistrationToken(token).getBody();
        } catch (Exception e) {
            model.addAttribute("message", e.getMessage());
            return "error";
        }
        model.addAttribute("name", tutor.getName());
        model.addAttribute("surname", tutor.getSurname());
        model.addAttribute("success", true);
        model.addAttribute("message", "Account confirmed successfully");
        model.addAttribute("websiteURL", websiteURL);
        model.addAttribute("path", tutorPath);
        return "confirm_account";
    }
}
