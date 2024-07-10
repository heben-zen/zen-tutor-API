package com.heben.zen.tutor;

import com.heben.zen.registration.token.ConfirmationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.heben.zen.registration.token.ConfirmationTokenService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TutorService implements UserDetailsService {
    private final TutorRepository tutorRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final ConfirmationTokenService confirmationTokenService;
    public TutorService(TutorRepository tutorRepository, BCryptPasswordEncoder bCryptPasswordEncoder, ConfirmationTokenService confirmationTokenService) {
        this.tutorRepository = tutorRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.confirmationTokenService = confirmationTokenService;

    }
    public void logInTutor(Tutor tutor) {
        // TODO: implement logInTutor instead of having a separate class "TutorRegistrationService"
    }
    public Tutor getTutor(String tutorEmail) {
        return tutorRepository.findTutorByEmail(tutorEmail).orElseThrow(() -> new IllegalStateException("tutor with email " + tutorEmail + " does not exists"));
    }

    public void enableTutor(String email) {
        tutorRepository.enableTutor(email);
    }


    public List<Tutor> getTutors() {
        return tutorRepository.findAll();
    }

    public String addNewTutor(Tutor tutor) {
        Optional<Tutor> userOptional = tutorRepository.findTutorByEmail(tutor.getEmail());
        if (userOptional.isPresent()) {
            // TODO check if attributes are the same and
            // TODO if email not confirmed send again confirmation email.
            throw new IllegalStateException("Email taken");
        }
        String encoded_password = bCryptPasswordEncoder.encode(tutor.getPassword());
        tutor.setPassword(encoded_password);
//        tutor.setCreation_date(new Date());
//        tutor.setLast_update(new Date());
        tutorRepository.save(tutor);
        String token = UUID.randomUUID().toString();
        ConfirmationToken confirmationToken = new ConfirmationToken(
                token,
                LocalDateTime.now(),
                LocalDateTime.now().plusMinutes(30),
                tutor
        );
        confirmationTokenService.saveConfirmationToken(confirmationToken);
        return token;

    }

    public void deleteTutor(Long tutorId) {
        boolean exists = tutorRepository.existsById(tutorId);
        if (!exists) {
            throw new IllegalStateException("tutor with id " + tutorId + " does not exists");
        }
        tutorRepository.deleteById(tutorId);
    }

    public void updateTutor(Long tutorId, String name, String surname, String phone_number, String email, String password, TutorRole tutorRole, Boolean locked, Boolean enabled, String bio, List<String> subjects) {
        Tutor tutor = tutorRepository.findById(tutorId).orElseThrow(() -> new IllegalStateException("tutor with id " + tutorId + " does not exists"));
        if (name != null && name.length() > 0 && !tutor.getName().equals(name)) {
            tutor.setName(name);
        }
        if (surname != null && surname.length() > 0 && !tutor.getSurname().equals(surname)) {
            tutor.setSurname(surname);
        }
        if (phone_number != null && phone_number.length() > 0 && !tutor.getPhone_number().equals(phone_number)) {
            tutor.setPhone_number(phone_number);
        }
        if (email != null && email.length() > 0 && !tutor.getEmail().equals(email)) {
            tutor.setEmail(email);
        }
        if (password != null && password.length() > 0 && !tutor.getPassword().equals(password)) {
            tutor.setPassword(password);
        }
        if (tutorRole != null && !tutor.getTutorRole().equals(tutorRole)) {
            tutor.setTutorRole(tutorRole);
        }
        if (locked != null && !tutor.getLocked().equals(locked)) {
            tutor.setLocked(locked);
        }
        if (enabled != null && !tutor.getEnabled().equals(enabled)) {
//            tutorRepository.enableTutor(email);
            tutor.setEnabled(enabled);
        }
        if (bio != null && bio.length() > 0 && !tutor.getBio().equals(bio)) {
            tutor.setBio(bio);
        }
        if (subjects != null && !tutor.getSubjects().equals(subjects)) {
            tutor.setSubjects(subjects);
        }
        tutorRepository.save(tutor);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return tutorRepository.findTutorByEmail(username).orElseThrow(() -> new UsernameNotFoundException("tutor with email " + username + " does not exists"));
    }
}
