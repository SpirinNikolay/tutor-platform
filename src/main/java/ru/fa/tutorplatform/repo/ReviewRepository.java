package ru.fa.tutorplatform.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.tutorplatform.domain.Review;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByBookingId(Long bookingId);

    List<Review> findByTutorId(Long tutorId);

    // ✅ ВАЖНО: fetch student + user, иначе в шаблоне будет LazyInitializationException
    @Query("""
        select r from Review r
        join fetch r.student s
        join fetch s.user su
        where r.tutor.id = :tutorId
        order by r.createdAt desc
    """)
    List<Review> findByTutorIdWithStudentUser(@Param("tutorId") Long tutorId);
}
