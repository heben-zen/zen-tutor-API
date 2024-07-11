package com.heben.zen.contact;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {
    private final ContactRepository contactRepository;
    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }
    public void postMessage(ContactMessage message) {
        contactRepository.save(message);
    }
    public List<ContactMessage> getAllMessages() {
        return contactRepository.findAll();
    }
}
