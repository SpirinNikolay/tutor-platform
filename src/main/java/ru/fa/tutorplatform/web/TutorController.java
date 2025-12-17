package ru.fa.tutorplatform.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.tutorplatform.repo.AvailabilitySlotRepository;
import ru.fa.tutorplatform.repo.ReviewRepository;
import ru.fa.tutorplatform.repo.SubjectRepository;
import ru.fa.tutorplatform.security.AuthUser;
import ru.fa.tutorplatform.service.TutorService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

@Controller
@RequestMapping("/tutors")
public class TutorController {

    private final TutorService tutorService;
    private final SubjectRepository subjectRepository;
    private final AvailabilitySlotRepository slotRepository;
    private final ReviewRepository reviewRepository;

    public TutorController(TutorService tutorService,
                           SubjectRepository subjectRepository,
                           AvailabilitySlotRepository slotRepository,
                           ReviewRepository reviewRepository) {
        this.tutorService = tutorService;
        this.subjectRepository = subjectRepository;
        this.slotRepository = slotRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("tutors", tutorService.searchByNameWithUserAndSubjects(q));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("currentUserId", currentUserIdOrNull());
        return "tutors/list";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model) {
        var tutor = tutorService.findByIdWithUserAndSubjects(id);
        model.addAttribute("tutor", tutor);

        model.addAttribute("slots",
                slotRepository.findFutureByTutorId(tutor.getId(), Instant.now()));

        model.addAttribute("reviews",
                reviewRepository.findByTutorIdWithStudentUser(tutor.getId()));

        // ✅ добавили
        model.addAttribute("currentUserId", currentUserIdOrNull());

        return "tutors/show";
    }


    // ✅ только для репетитора
    @PreAuthorize("hasRole('TUTOR')")
    @GetMapping("/me/edit")
    public String editMyProfile(Model model, RedirectAttributes ra) {
        Long uid = requireCurrentUserId();

        try {
            model.addAttribute("me", tutorService.findMyTutorWithUserAndSubjects(uid));
            model.addAttribute("allSubjects", subjectRepository.findAll());
            return "tutors/edit";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/tutors";
        }
    }

    @PreAuthorize("hasRole('TUTOR')")
    @PostMapping("/me/edit")
    public String updateMyProfile(@RequestParam(required = false) BigDecimal hourlyRate,
                                  @RequestParam(required = false) Set<Long> subjectIds,
                                  RedirectAttributes ra) {

        Long uid = requireCurrentUserId();
        tutorService.updateMyProfile(uid, hourlyRate, subjectIds);

        ra.addFlashAttribute("msg", "Профиль обновлен");
        return "redirect:/tutors";
    }

    private Long currentUserIdOrNull() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        Object principal = auth.getPrincipal();
        if (principal instanceof AuthUser au) return au.getUserId();
        return null;
    }

    private Long requireCurrentUserId() {
        Long id = currentUserIdOrNull();
        if (id == null) throw new IllegalStateException("Не авторизован");
        return id;
    }
}
