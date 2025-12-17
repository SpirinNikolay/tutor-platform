package ru.fa.tutorplatform.domain;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class TutorSubjectId implements Serializable {

    private Long tutorId;
    private Long subjectId;

    public TutorSubjectId() {
    }

    public TutorSubjectId(Long tutorId, Long subjectId) {
        this.tutorId = tutorId;
        this.subjectId = subjectId;
    }

    public Long getTutorId() {
        return tutorId;
    }

    public void setTutorId(Long tutorId) {
        this.tutorId = tutorId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TutorSubjectId)) return false;
        TutorSubjectId that = (TutorSubjectId) o;
        return Objects.equals(tutorId, that.tutorId)
                && Objects.equals(subjectId, that.subjectId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tutorId, subjectId);
    }
}
