package ru.fa.tutorplatform.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.tutorplatform.domain.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsBySlotId(Long slotId);

    // ТВОЙ МЕТОД - оставляем как есть (может использоваться в других местах)
    @Query("""
        select b from Booking b
        join fetch b.slot s
        join fetch s.tutor t
        join fetch t.user tu
        where b.student.id = :studentId
        order by b.createdAt desc
    """)
    List<Booking> findMyBookings(@Param("studentId") Long studentId);

    // ТВОЙ МЕТОД - оставляем как есть
    @Query("""
        select b from Booking b
        join fetch b.slot s
        join fetch s.tutor t
        join fetch t.user
        join fetch b.student st
        join fetch st.user
        where b.id = :id
    """)
    Optional<Booking> findByIdWithAll(@Param("id") Long id);

    // ✅ ДОБАВЛЯЕМ: тот же список, но сразу с review (нужно для bookings/my.html)
    // Ничего старого не ломает: это новый метод.
    @Query("""
        select b from Booking b
        join fetch b.slot s
        join fetch s.tutor t
        join fetch t.user tu
        left join fetch b.review r
        where b.student.id = :studentId
        order by b.createdAt desc
    """)
    List<Booking> findMyBookingsWithReview(@Param("studentId") Long studentId);

    // ✅ ДОБАВЛЯЕМ: для страницы создания отзыва (подтягиваем review тоже)
    @Query("""
        select b from Booking b
        join fetch b.slot s
        join fetch s.tutor t
        join fetch t.user
        join fetch b.student st
        join fetch st.user
        left join fetch b.review r
        where b.id = :id
    """)
    Optional<Booking> findByIdWithAllAndReview(@Param("id") Long id);
}
