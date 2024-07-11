package com.heben.zen.contact;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/contact")
public class ContactController {
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }
    @PostMapping("/msgs")
    public ResponseEntity<HttpStatus> postMessage(ContactMessage msg) {
        contactService.postMessage(msg);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/msgs")
    public List<ContactMessage> getAllMessages() {
        return contactService.getAllMessages();
    }
}
