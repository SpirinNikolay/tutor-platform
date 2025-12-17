package ru.fa.tutorplatform.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "tutors")
public class Tutor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Lob
    private String bio;

    @Column(name = "hourly_rate", precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    @Column(name = "avg_rating", precision = 3, scale = 2)
    private BigDecimal avgRating;

    @ManyToMany
    @JoinTable(
            name = "tutor_subjects",
            joinColumns = @JoinColumn(name = "tutor_id"),
            inverseJoinColumns = @JoinColumn(name = "subject_id")
    )
    private Set<Subject> subjects = new HashSet<>();

    public Tutor() {}

    public Long getId() { return id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }

    public BigDecimal getAvgRating() { return avgRating; }
    public void setAvgRating(BigDecimal avgRating) { this.avgRating = avgRating; }

    public Set<Subject> getSubjects() { return subjects; }

    // ✅ добавляем: удобно для "заменить предметы целиком" в сервисе
    public void setSubjects(Set<Subject> subjects) {
        this.subjects = (subjects == null) ? new HashSet<>() : subjects;
    }

    // helpers под ManyToMany
    public void addSubject(Subject subject) {
        if (subject != null) subjects.add(subject);
    }

    public void removeSubject(Subject subject) {
        if (subject != null) subjects.remove(subject);
    }

    // ✅ важно для работы contains() / checked в thymeleaf
    // сравнение по id (когда сущность уже сохранена)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tutor)) return false;
        Tutor tutor = (Tutor) o;
        return id != null && Objects.equals(id, tutor.id);
    }

    @Override
    public int hashCode() {
        return 31;
    }
}
