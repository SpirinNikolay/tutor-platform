package ru.fa.tutorplatform.service;

import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import ru.fa.tutorplatform.domain.Booking;
import ru.fa.tutorplatform.domain.BookingStatus;
import ru.fa.tutorplatform.domain.Review;
import ru.fa.tutorplatform.repo.BookingRepository;
import ru.fa.tutorplatform.repo.ReviewRepository;

@Service
public class ReviewService {

    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;

    public ReviewService(BookingRepository bookingRepository,
                         ReviewRepository reviewRepository) {
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
    }

    // ✅ ВАЖНО: readOnly-транзакция + fetch-метод, чтобы не словить LazyInitializationException при open-in-view=false
    @Transactional(Transactional.TxType.SUPPORTS)
    public Booking getBookingForReview(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findByIdWithAllAndReview(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Бронирование не найдено"));

        if (!booking.getStudent().getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Это не ваше занятие");
        }

        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new IllegalStateException("Занятие не завершено");
        }

        if (booking.getReview() != null) {
            throw new IllegalStateException("Отзыв уже существует");
        }

        return booking;
    }

    @Transactional
    public void createReview(Long bookingId, Long userId, Review review) {
        Booking booking = getBookingForReview(bookingId, userId);

        // простая валидация под демо (чтобы не падало от пустых значений)
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException("Оценка должна быть от 1 до 5");
        }

        review.setBooking(booking);
        review.setStudent(booking.getStudent());
        review.setTutor(booking.getSlot().getTutor());

        reviewRepository.save(review);
    }
}
