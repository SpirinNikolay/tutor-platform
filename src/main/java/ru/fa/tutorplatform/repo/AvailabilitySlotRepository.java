package ru.fa.tutorplatform.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.tutorplatform.domain.AvailabilitySlot;

import java.time.Instant;
import java.util.List;

public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {

    @Query("""
        select s from AvailabilitySlot s
        where s.tutor.id = :tutorId
        order by s.startTs asc
    """)
    List<AvailabilitySlot> findByTutorIdOrderByStart(@Param("tutorId") Long tutorId);

    @Query("""
        select s from AvailabilitySlot s
        where s.tutor.id = :tutorId
          and s.endTs > :now
        order by s.startTs asc
    """)
    List<AvailabilitySlot> findFutureByTutorId(@Param("tutorId") Long tutorId, @Param("now") Instant now);

    @Query("""
        select count(s) > 0 from AvailabilitySlot s
        where s.tutor.id = :tutorId
          and s.startTs < :endTs
          and s.endTs > :startTs
    """)
    boolean existsOverlapping(@Param("tutorId") Long tutorId,
                              @Param("startTs") Instant startTs,
                              @Param("endTs") Instant endTs);
}
