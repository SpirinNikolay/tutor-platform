package ru.fa.tutorplatform.service;

import org.springframework.stereotype.Service;
import ru.fa.tutorplatform.domain.Subject;
import ru.fa.tutorplatform.repo.SubjectRepository;

import java.util.List;
import java.util.Set;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    // используется в tutors/list
    public List<Subject> findAll() {
        return subjectRepository.findAll();
    }

    // используется при обновлении профиля репетитора
    public Set<Subject> findAllByIds(Set<Long> ids) {
        return Set.copyOf(subjectRepository.findAllById(ids));
    }
}
