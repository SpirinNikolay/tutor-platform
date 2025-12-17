package ru.fa.tutorplatform.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.tutorplatform.domain.*;
import ru.fa.tutorplatform.repo.StudentRepository;
import ru.fa.tutorplatform.repo.TutorRepository;
import ru.fa.tutorplatform.repo.UserRepository;
import ru.fa.tutorplatform.security.JwtService;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository users;
    private final StudentRepository students;
    private final TutorRepository tutors;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users,
                       StudentRepository students,
                       TutorRepository tutors,
                       PasswordEncoder encoder,
                       JwtService jwt) {
        this.users = users;
        this.students = students;
        this.tutors = tutors;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public void register(String email, String fullName, String password, Role role) {
        String e = email == null ? "" : email.trim().toLowerCase();
        String fn = fullName == null ? "" : fullName.trim();
        String pw = password == null ? "" : password;

        if (e.isBlank()) throw new IllegalArgumentException("Email не может быть пустым");
        if (fn.isBlank()) throw new IllegalArgumentException("ФИО не может быть пустым");
        if (pw.isBlank()) throw new IllegalArgumentException("Пароль не может быть пустым");
        if (role == null) throw new IllegalArgumentException("Роль не выбрана");

        if (users.existsByEmail(e)) throw new IllegalArgumentException("Пользователь с таким email уже существует");

        User u = new User();
        u.setEmail(e);
        u.setFullName(fn);
        u.setPasswordHash(encoder.encode(pw));
        u.setRole(role);
        u.setCreatedAt(LocalDateTime.now());
        users.save(u);

        if (role == Role.STUDENT) {
            Student s = new Student();
            s.setUser(u);
            s.setLevel(null);
            students.save(s);
        } else if (role == Role.TUTOR) {
            Tutor t = new Tutor();
            t.setUser(u);
            t.setBio(null);
            t.setHourlyRate(null);
            t.setAvgRating(null);
            tutors.save(t);
        }
    }

    /**
     * ✅ Новый метод: возвращает и токен, и роль — для умного редиректа
     */
    @Transactional(readOnly = true)
    public AuthResult loginAndIssue(String email, String password) {
        String e = email == null ? "" : email.trim().toLowerCase();
        String pw = password == null ? "" : password;

        if (e.isBlank() || pw.isBlank())
            throw new IllegalArgumentException("Неверный email или пароль");

        User u = users.findByEmail(e)
                .orElseThrow(() -> new IllegalArgumentException("Неверный email или пароль"));

        if (!encoder.matches(pw, u.getPasswordHash()))
            throw new IllegalArgumentException("Неверный email или пароль");

        String token = jwt.issueToken(u.getId(), u.getEmail(), u.getRole());
        return new AuthResult(token, u.getRole());
    }

    /**
     * ✅ Старый метод оставляем, чтобы ничего не сломать в другом коде
     */
    @Transactional(readOnly = true)
    public String loginAndIssueToken(String email, String password) {
        return loginAndIssue(email, password).token();
    }
}
