package com.heben.zen.login.session_token;

import com.heben.zen.student.Student;
import com.heben.zen.student.StudentRepository;
import com.heben.zen.tutor.Tutor;
import com.heben.zen.tutor.TutorRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class SessionTokenService {
    private final SessionTokenRepository sessionTokenRepository;
    private final TutorRepository tutorRepository;
    private final StudentRepository studentRepository;

    public SessionTokenService(
                               TutorRepository tutorRepository,
                               StudentRepository studentRepository,
            SessionTokenRepository sessionTokenRepository){
        this.tutorRepository = tutorRepository;
        this.studentRepository = studentRepository;
        this.sessionTokenRepository = sessionTokenRepository;
    }

    public SessionToken generateNewStudentToken(long id){
        SessionToken sessionToken = new SessionToken(null, id, UUID.randomUUID().toString());
        sessionTokenRepository.save(sessionToken);
        return sessionToken;
    }

    public SessionToken generateNewTutorToken(long id){
        SessionToken sessionToken = new SessionToken(id, null, UUID.randomUUID().toString());
        sessionTokenRepository.save(sessionToken);
        return sessionToken;
    }

    public boolean isSessionTokenExpired(String username, String token){
        return sessionTokenRepository.isSessionTokenExpired(username, token);
    }
    public Optional<SessionToken> findTutorSessionToken(String username, String token){
        Optional<Tutor> tutor = tutorRepository.findByEmail(username);
        if (tutor.isEmpty()) return Optional.empty();
        return sessionTokenRepository.findTutorSessionToken(tutor.get().getId(), token);
    }

    public Optional<SessionToken> findStudentSessionToken(String username, String token){
        Optional<Student> student = studentRepository.findByEmail(username);
        if (student.isEmpty()) return Optional.empty();
        return sessionTokenRepository.findStudentSessionToken(student.get().getId(), token);
    }

    public void deleteSessionToken(String username, String token) {
        sessionTokenRepository.deleteSessionToken(username, token);
    }

    public void deleteAllSessionTokensForUser(long id) {
        sessionTokenRepository.deleteAllSessionTokensForUser(id);
    }
}
