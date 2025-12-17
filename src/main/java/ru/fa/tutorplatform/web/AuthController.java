package ru.fa.tutorplatform.web;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.fa.tutorplatform.domain.Role;
import ru.fa.tutorplatform.service.AuthService;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpServletResponse res,
                          Model model) {
        try {
            var result = auth.loginAndIssue(email, password);

            Cookie c = new Cookie("access_token", result.token());
            c.setHttpOnly(true);
            c.setPath("/");
            // c.setSecure(true); // включишь на https
            c.setMaxAge(60 * 60);
            res.addCookie(c);

            // ✅ умный редирект
            return switch (result.role()) {
                case ADMIN -> "redirect:/admin/users";
                case TUTOR -> "redirect:/tutors/me/edit";
                default -> "redirect:/tutors";
            };
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String email,
                             @RequestParam String fullName,
                             @RequestParam String password,
                             @RequestParam String role,
                             Model model) {
        try {
            Role r = Role.valueOf(role);
            auth.register(email, fullName, password, r);
            return "redirect:/auth/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpServletResponse res) {
        Cookie c = new Cookie("access_token", "");
        c.setPath("/");
        c.setHttpOnly(true);
        c.setMaxAge(0);
        res.addCookie(c);
        return "redirect:/auth/login";
    }
}
