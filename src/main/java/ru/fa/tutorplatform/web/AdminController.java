package ru.fa.tutorplatform.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.tutorplatform.domain.Role;
import ru.fa.tutorplatform.repo.UserRepository;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository users;

    public AdminController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/users")
    public String usersPage(Model model) {
        model.addAttribute("users", users.findAll());
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam String role,
                             RedirectAttributes ra) {

        Role newRole = Role.valueOf(role);

        return users.findById(id).map(u -> {
            u.setRole(newRole);
            users.save(u);
            ra.addFlashAttribute("msg", "Роль обновлена");
            return "redirect:/admin/users";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Пользователь не найден");
            return "redirect:/admin/users";
        });
    }
}
