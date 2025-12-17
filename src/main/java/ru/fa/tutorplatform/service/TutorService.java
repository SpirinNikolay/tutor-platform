package ru.fa.tutorplatform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.tutorplatform.domain.Subject;
import ru.fa.tutorplatform.domain.Tutor;
import ru.fa.tutorplatform.repo.SubjectRepository;
import ru.fa.tutorplatform.repo.TutorRepository;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class TutorService {

    private final TutorRepository tutorRepository;
    private final SubjectRepository subjectRepository;

    public TutorService(TutorRepository tutorRepository,
                        SubjectRepository subjectRepository) {
        this.tutorRepository = tutorRepository;
        this.subjectRepository = subjectRepository;
    }

    @Transactional(readOnly = true)
    public List<Tutor> findAllWithUserAndSubjects() {
        return tutorRepository.findAllWithUserAndSubjects();
    }

    @Transactional(readOnly = true)
    public Tutor findByIdWithUserAndSubjects(Long id) {
        return tutorRepository.findByIdWithUserAndSubjects(id)
                .orElseThrow(() -> new IllegalArgumentException("Репетитор не найден"));
    }

    // ✅ Используется для /tutors/me/edit (иначе будет LazyInitializationException)
    @Transactional(readOnly = true)
    public Tutor findMyTutorWithUserAndSubjects(Long userId) {
        return tutorRepository.findByUserIdWithUserAndSubjects(userId)
                .orElseThrow(() -> new IllegalStateException("Профиль репетитора не найден"));
    }

    @Transactional(readOnly = true)
    public List<Tutor> searchByNameWithUserAndSubjects(String q) {
        String s = (q == null) ? "" : q.trim();
        if (s.isBlank()) return findAllWithUserAndSubjects();
        return tutorRepository.searchByNameWithUserAndSubjects(s);
    }

    // ✅ subjectIds может быть null/empty
    @Transactional
    public void updateMyProfile(Long userId,
                                BigDecimal hourlyRate,
                                Set<Long> subjectIds) {

        Tutor tutor = findMyTutorWithUserAndSubjects(userId);

        tutor.setHourlyRate(hourlyRate);

        if (subjectIds == null || subjectIds.isEmpty()) {
            tutor.setSubjects(Set.of());
            return;
        }

        Set<Subject> subjects = new HashSet<>(subjectRepository.findAllById(subjectIds));
        tutor.setSubjects(subjects);
    }
}
