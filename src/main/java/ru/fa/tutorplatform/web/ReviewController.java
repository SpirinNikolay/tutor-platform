package ru.fa.tutorplatform.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.fa.tutorplatform.domain.Review;
import ru.fa.tutorplatform.security.AuthUser;
import ru.fa.tutorplatform.service.ReviewService;

@Controller
@RequestMapping("/reviews")
@PreAuthorize("hasRole('STUDENT')")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/create/{bookingId}")
    public String createForm(@PathVariable Long bookingId, Model model) {
        var booking = reviewService.getBookingForReview(bookingId, currentUserId());
        model.addAttribute("booking", booking);
        model.addAttribute("review", new Review());
        return "reviews/create";
    }

    @PostMapping("/create/{bookingId}")
    public String create(@PathVariable Long bookingId,
                         @ModelAttribute Review review) {
        reviewService.createReview(bookingId, currentUserId(), review);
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
