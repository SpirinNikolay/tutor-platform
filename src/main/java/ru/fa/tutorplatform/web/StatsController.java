package ru.fa.tutorplatform.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.fa.tutorplatform.repo.*;

@Controller
public class StatsController {

    private final UserRepository users;
    private final TutorRepository tutors;
    private final BookingRepository bookings;
    private final ReviewRepository reviews;

    public StatsController(UserRepository users,
                           TutorRepository tutors,
                           BookingRepository bookings,
                           ReviewRepository reviews) {
        this.users = users;
        this.tutors = tutors;
        this.bookings = bookings;
        this.reviews = reviews;
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("usersCount", users.count());
        model.addAttribute("tutorsCount", tutors.count());
        model.addAttribute("bookingsCount", bookings.count());
        model.addAttribute("reviewsCount", reviews.count());
        return "stats";
    }
}
