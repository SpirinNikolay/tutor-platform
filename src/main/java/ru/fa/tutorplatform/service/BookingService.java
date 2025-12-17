package ru.fa.tutorplatform.service;

import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import ru.fa.tutorplatform.domain.AvailabilitySlot;
import ru.fa.tutorplatform.domain.Booking;
import ru.fa.tutorplatform.domain.BookingStatus;
import ru.fa.tutorplatform.domain.Student;
import ru.fa.tutorplatform.repo.AvailabilitySlotRepository;
import ru.fa.tutorplatform.repo.BookingRepository;
import ru.fa.tutorplatform.repo.StudentRepository;

import java.time.Instant;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final StudentRepository studentRepository;
    private final AvailabilitySlotRepository slotRepository;

    public BookingService(BookingRepository bookingRepository,
                          StudentRepository studentRepository,
                          AvailabilitySlotRepository slotRepository) {
        this.bookingRepository = bookingRepository;
        this.studentRepository = studentRepository;
        this.slotRepository = slotRepository;
    }

    public List<Booking> myBookings(Long userId) {
        Long studentId = findStudentByUserId(userId).getId();
        return bookingRepository.findMyBookingsWithReview(studentId);
    }

    @Transactional
    public void bookSlot(Long userId, Long slotId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Профиль STUDENT не найден"));

        AvailabilitySlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Слот не найден"));

        // ✅ нельзя бронировать прошедший слот
        if (slot.getStartTs() != null && slot.getStartTs().isBefore(Instant.now())) {
            throw new IllegalStateException("Нельзя бронировать прошедший слот");
        }

        if (bookingRepository.existsBySlotId(slotId)) {
            throw new IllegalStateException("Этот слот уже забронирован");
        }

        Booking b = new Booking();
        b.setSlot(slot);
        b.setStudent(student);

        // ДЕМО: создаём PENDING (как у тебя)
        b.setStatus(BookingStatus.PENDING);

        bookingRepository.save(b);
    }

    @Transactional
    public void completeBooking(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findByIdWithAllAndReview(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Бронирование не найдено"));

        if (!booking.getStudent().getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Это не ваше бронирование");
        }

        // ✅ ДЕМО-логика: разрешаем завершать из PENDING или CONFIRMED
        // (потому что CONFIRMED-флоу у тебя пока нет)
        if (booking.getStatus() == BookingStatus.CANCELED) {
            throw new IllegalStateException("Нельзя завершить отменённое бронирование");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            return; // уже завершено — просто не падаем
        }

        booking.setStatus(BookingStatus.COMPLETED);
    }

    private Student findStudentByUserId(Long userId) {
        return studentRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Профиль STUDENT не найден для userId=" + userId));
    }
}
