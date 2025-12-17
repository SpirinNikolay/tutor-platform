package ru.fa.tutorplatform.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.tutorplatform.security.AuthUser;
import ru.fa.tutorplatform.service.AvailabilitySlotService;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Controller
@RequestMapping("/slots")
@PreAuthorize("hasRole('TUTOR')")
public class MySlotsController {

    private final AvailabilitySlotService slotService;

    public MySlotsController(AvailabilitySlotService slotService) {
        this.slotService = slotService;
    }

    @GetMapping("/me")
    public String mySlots(Model model) {
        Long uid = currentUserId();
        model.addAttribute("slots", slotService.mySlots(uid));
        return "slots/my";
    }

    @PostMapping("/me")
    public String addSlot(@RequestParam String start,
                          @RequestParam String end,
                          RedirectAttributes ra) {
        try {
            Long uid = currentUserId();

            // input type="datetime-local" -> LocalDateTime
            LocalDateTime s = LocalDateTime.parse(start);
            LocalDateTime e = LocalDateTime.parse(end);

            var zone = ZoneId.systemDefault();
            slotService.addMySlot(uid, s.atZone(zone).toInstant(), e.atZone(zone).toInstant());

            ra.addFlashAttribute("msg", "Слот добавлен");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/slots/me";
    }

    @PostMapping("/me/{id}/delete")
    public String deleteSlot(@PathVariable Long id, RedirectAttributes ra) {
        try {
            slotService.deleteMySlot(currentUserId(), id);
            ra.addFlashAttribute("msg", "Слот удален");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/slots/me";
    }

    private Long currentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthUser au)) {
            throw new IllegalStateException("Не авторизован");
        }
        return au.getUserId();
    }
}
