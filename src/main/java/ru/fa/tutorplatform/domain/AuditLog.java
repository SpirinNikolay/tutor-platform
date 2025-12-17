package ru.fa.tutorplatform.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; // может быть null (анонимные действия)

    @Column(nullable = false, length = 255)
    private String action;

    @Column(name = "at", nullable = false)
    private Instant at = Instant.now();

    // getters/setters
}

