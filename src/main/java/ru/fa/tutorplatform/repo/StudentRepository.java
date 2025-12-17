package ru.fa.tutorplatform.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.fa.tutorplatform.domain.Student;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Находим профиль студента по user.id
     * Используется при бронировании слота
     */
    Optional<Student> findByUserId(Long userId);
}
