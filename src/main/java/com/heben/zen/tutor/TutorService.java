package com.heben.zen.tutor;

import com.heben.zen.fileserver.Uploads;
import com.heben.zen.registration.token.ConfirmationToken;
import com.heben.zen.tutor.subject.Subject;
import com.heben.zen.tutor.subject.SubjectService;
import com.heben.zen.user.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.heben.zen.registration.token.ConfirmationTokenService;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class TutorService implements UserDetailsService {
    private final TutorRepository tutorRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final ConfirmationTokenService confirmationTokenService;
    private final SubjectService subjectService;
    private final Uploads uploads;
    private final UserRepository userRepository;
    private final UserService userService;

    public TutorService(TutorRepository tutorRepository, BCryptPasswordEncoder bCryptPasswordEncoder, ConfirmationTokenService confirmationTokenService, SubjectService subjectService, Uploads uploads,
                        UserRepository userRepository, UserService userService) {
        this.tutorRepository = tutorRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.confirmationTokenService = confirmationTokenService;
        this.subjectService = subjectService;
        this.uploads = uploads;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    public Tutor getTutor(String tutorEmail) {
        return tutorRepository.findByEmail(tutorEmail).orElseThrow(() -> new IllegalStateException("tutor with email " + tutorEmail + " does not exists"));
    }

    public ResponseEntity<String> enableTutor(String email) {
        int affected_rows = tutorRepository.enableUser(email);
        if (affected_rows > 0) {
            return ResponseEntity.ok("Account enabled successfully");
        } else {
            return ResponseEntity.badRequest().body("Unable to enable account");
        }
    }


    public List<Tutor> getTutors() {
        return tutorRepository.findAll();
    }

    public ConfirmationToken addNewTutor(Tutor tutor) {
        Optional<User> userOptional = userRepository.findByEmail(tutor.getEmail());
        tutor.setUserRole(UserRole.TUTOR);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            // Tutor is already registered
            if (user.isEnabled()) throw new IllegalStateException("Email already taken");
            else if (!user.isEnabled()) {
                // Tutor is not enabled, so registering again
                userService.deleteUser(user.getId());
            }
        }
        String encoded_password = bCryptPasswordEncoder.encode(tutor.getPassword());
        tutor.setPassword(encoded_password);
        tutor.setCreation_date(new Date());
        tutor.setLast_update(new Date());
        tutorRepository.save(tutor);
        return confirmationTokenService.createNewToken(tutor, UserRole.TUTOR);

    }

    public void deleteTutor(Long tutorId) {
        boolean exists = tutorRepository.existsById(tutorId);
        if (!exists) {
            throw new IllegalStateException("tutor with id " + tutorId + " does not exists");
        }
        // Delete any confirmation tokens associated with this tutor
        confirmationTokenService.deleteTokensByUserID(tutorId);
        tutorRepository.deleteById(tutorId);
    }

    public void updateTutor(Long tutorId, String name, String surname, String phone_number, String email, String password, UserRole userRole, Boolean locked, Boolean enabled, String bio, List<String> subjects) {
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
        if (userRole != null && !tutor.getUserRole().equals(userRole)) {
            tutor.setUserRole(userRole);
        }
        if (locked != null && !tutor.isLocked().equals(locked)) {
            tutor.setLocked(locked);
        }
        if (enabled != null && tutor.isEnabled() != enabled) {
            tutor.setEnabled(enabled);
        }
        if (bio != null && bio.length() > 0 && !tutor.getBio().equals(bio)) {
            tutor.setBio(bio);
        }
        if (subjects != null && !tutor.getSubjects().equals(subjects)) {
            List<Subject> newSubjects = subjectService.findSubjectsByNames(subjects);
            tutor.setSubjects(newSubjects);
        }
        tutorRepository.save(tutor);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return tutorRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("tutor with email " + username + " does not exists"));
    }

    public ResponseEntity<String> updateProfilePicture(Long id, MultipartFile profile_picture) {
        Tutor tutor = tutorRepository.findById(id).orElseThrow(() -> new IllegalStateException("tutor with id " + id + " does not exist"));
        String newFileName = String.format("%s-%s", tutor.getEmail(), profile_picture.getOriginalFilename());
        tutor.setProfilePicture_name(newFileName);
        tutorRepository.save(tutor);
        try {
            uploads.uploadProfilePicture(profile_picture, newFileName);
        } catch (Exception e) {
            tutor.setProfilePicture_name(null);
            tutorRepository.save(tutor);
            return ResponseEntity.badRequest().body("An error occurred while updating profile picture");
        }
        return ResponseEntity.ok("Profile picture updated successfully");
    }
}
