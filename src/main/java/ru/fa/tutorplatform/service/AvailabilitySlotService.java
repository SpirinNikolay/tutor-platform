package ru.fa.tutorplatform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.tutorplatform.domain.AvailabilitySlot;
import ru.fa.tutorplatform.domain.Tutor;
import ru.fa.tutorplatform.repo.AvailabilitySlotRepository;
import ru.fa.tutorplatform.repo.BookingRepository;
import ru.fa.tutorplatform.repo.TutorRepository;

import java.time.Instant;
import java.util.List;

@Service
public class AvailabilitySlotService {

    private final AvailabilitySlotRepository slots;
    private final TutorRepository tutors;
    private final BookingRepository bookings;

    public AvailabilitySlotService(AvailabilitySlotRepository slots,
                                   TutorRepository tutors,
                                   BookingRepository bookings) {
        this.slots = slots;
        this.tutors = tutors;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public List<AvailabilitySlot> mySlots(Long userId) {
        Tutor t = tutors.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Профиль репетитора не найден"));
        return slots.findByTutorIdOrderByStart(t.getId());
    }

    @Transactional
    public void addMySlot(Long userId, Instant startTs, Instant endTs) {
        if (startTs == null || endTs == null) throw new IllegalArgumentException("Нужно указать время");
        if (!endTs.isAfter(startTs)) throw new IllegalArgumentException("Конец должен быть позже начала");

        Tutor t = tutors.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Профиль репетитора не найден"));

        if (slots.existsOverlapping(t.getId(), startTs, endTs)) {
            throw new IllegalArgumentException("Слот пересекается с уже существующим");
        }

        AvailabilitySlot s = new AvailabilitySlot();
        s.setTutor(t);
        s.setStartTs(startTs);
        s.setEndTs(endTs);
        slots.save(s);
    }

    @Transactional
    public void deleteMySlot(Long userId, Long slotId) {
        Tutor t = tutors.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Профиль репетитора не найден"));

        AvailabilitySlot s = slots.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Слот не найден"));

        if (!s.getTutor().getId().equals(t.getId())) {
            throw new IllegalArgumentException("Нельзя удалить чужой слот");
        }

        // ✅ ДЕМО: запрещаем удалять слот, если по нему уже есть бронь (иначе FK/слом истории)
        if (bookings.existsBySlotId(slotId)) {
            throw new IllegalStateException("Нельзя удалить слот: он уже забронирован");
        }

        slots.delete(s);
    }
}
