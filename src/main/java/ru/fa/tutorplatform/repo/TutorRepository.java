package ru.fa.tutorplatform.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.tutorplatform.domain.Tutor;

import java.util.List;
import java.util.Optional;

public interface TutorRepository extends JpaRepository<Tutor, Long> {

    @Query("""
        select distinct t
        from Tutor t
        join fetch t.user u
        left join fetch t.subjects s
    """)
    List<Tutor> findAllWithUserAndSubjects();

    @Query("""
    select distinct t
    from Tutor t
    join fetch t.user u
    left join fetch t.subjects s
    where lower(u.fullName) like lower(concat('%', :q, '%'))
""")
    List<Tutor> searchByNameWithUserAndSubjects(@Param("q") String q);

    @Query("""
    select t
    from Tutor t
    join fetch t.user u
    left join fetch t.subjects s
    where t.id = :id
""")
    Optional<Tutor> findByIdWithUserAndSubjects(@Param("id") Long id);


    // ✅ ВАЖНО: для /tutors/me/edit тоже нужны subjects (и user)
    @Query("""
        select t
        from Tutor t
        join fetch t.user
        left join fetch t.subjects
        where t.user.id = :userId
    """)
    Optional<Tutor> findByUserIdWithUserAndSubjects(@Param("userId") Long userId);



    // (можно оставить, но для UI лучше использовать fetch-версию)
    Optional<Tutor> findByUserId(Long userId);
}
