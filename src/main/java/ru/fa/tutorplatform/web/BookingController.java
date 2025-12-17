package ru.fa.tutorplatform.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.tutorplatform.security.AuthUser;
import ru.fa.tutorplatform.service.BookingService;

@Controller
@RequestMapping("/bookings")
@PreAuthorize("hasRole('STUDENT')")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/my")
    public String my(Model model) {
        model.addAttribute("bookings", bookingService.myBookings(currentUserId()));
        return "bookings/my";
    }

    // ✅ ВОТ ЭТОГО НЕ ХВАТАЛО:
    // Студент бронирует слот: POST /bookings/{slotId}
    @PostMapping("/{slotId}")
    public String book(@PathVariable Long slotId,
                       RedirectAttributes ra) {
        try {
            bookingService.bookSlot(currentUserId(), slotId);
            ra.addFlashAttribute("msg", "Слот забронирован");
            return "redirect:/bookings/my";
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            // возвращаемся обратно к репетитору, где нажимали кнопку
            return "redirect:/tutors/1"; // ⚠️ временно, см. ниже
        }
    }

    @PostMapping("/{bookingId}/complete")
    public String complete(@PathVariable Long bookingId, RedirectAttributes ra) {
        try {
            bookingService.completeBooking(currentUserId(), bookingId);
            ra.addFlashAttribute("msg", "Занятие завершено");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/bookings/my";
    }

    private Long currentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthUser au)) {
            throw new IllegalStateException("Не авторизован");
        }
        return au.getUserId();
    }
}
