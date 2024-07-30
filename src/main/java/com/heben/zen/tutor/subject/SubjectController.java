package com.heben.zen.tutor.subject;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("subjects")
public class SubjectController {
    private final SubjectRepository subjectRepository;
    private final SubjectService subjectService;

    public SubjectController(SubjectRepository subjectRepository, SubjectService subjectService) {
        this.subjectRepository = subjectRepository;
        this.subjectService = subjectService;
    }

    @GetMapping()
    public ResponseEntity<List<String>> getSubjects() {
        return ResponseEntity.ok(subjectService.getAllSubjects());
    }

    @PutMapping()
    public ResponseEntity<String> addSubject(String name) {
        Subject subject = new Subject();
        subject.setName(name);
        subjectRepository.save(subject);
        return ResponseEntity.ok("Subject added " + subject.getName());
    }

    @DeleteMapping()
    public ResponseEntity<String> deleteSubject(String name) {
        Optional<Subject> subject = subjectRepository.findByName(name);
        if (subject.isEmpty()) {
            return ResponseEntity.ok("Subject not found");
        }
        subjectRepository.deleteByName(name);
        return ResponseEntity.ok("Subject deleted");
    }

}
