package ru.fa.tutorplatform.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.fa.tutorplatform.domain.Role;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {

        var existing = SecurityContextHolder.getContext().getAuthentication();
        if (existing != null
                && existing.isAuthenticated()
                && !(existing instanceof AnonymousAuthenticationToken)) {
            chain.doFilter(req, res);
            return;
        }

        String token = extractTokenFromCookie(req, "access_token");
        if (token == null || token.isBlank() || !jwtService.isTokenValid(token)) {
            chain.doFilter(req, res);
            return;
        }

        try {
            Long userId = jwtService.extractUserId(token);
            String email = jwtService.extractEmail(token);
            Role role = jwtService.extractRole(token);

            AuthUser principal = new AuthUser(userId, email, role);

            var auth = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    principal.getAuthorities()
            );

            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (Exception e) {
            // Можно поставить логгер, но хотя бы не делаем вид что "все ок"
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(req, res);
    }

    private String extractTokenFromCookie(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
