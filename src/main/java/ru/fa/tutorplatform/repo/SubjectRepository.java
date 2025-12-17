package ru.fa.tutorplatform.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.fa.tutorplatform.domain.Subject;
import java.util.Optional;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByNameContainingIgnoreCase(String name);
    Optional<Subject> findByNameIgnoreCase(String name);
}
