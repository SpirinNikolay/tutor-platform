package ru.fa.tutorplatform.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.fa.tutorplatform.domain.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
}
