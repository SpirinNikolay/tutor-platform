package ru.fa.tutorplatform.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // ✅ CSRF отключен глобально — значит _csrf может быть null в шаблонах (мы это учли)
                .csrf(csrf -> csrf.disable())

                .headers(h -> h.frameOptions(f -> f.disable())) // H2 console
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // статика
                        .requestMatchers(
                                "/css/**", "/js/**", "/images/**", "/webjars/**",
                                "/favicon.ico"
                        ).permitAll()

                        // публичные страницы
                        .requestMatchers("/", "/auth/**", "/error/**", "/h2/**").permitAll()

                        // просмотр предметов/репетиторов — только авторизованные роли (как у тебя)
                        .requestMatchers(HttpMethod.GET, "/subjects/**").hasAnyRole("STUDENT", "TUTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/tutors/**").hasAnyRole("STUDENT", "TUTOR", "ADMIN")

                        // ✅ бронирования/отзывы — студент (если где-то нет @PreAuthorize, не словишь 403)
                        .requestMatchers(HttpMethod.POST, "/bookings/**").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/bookings/**").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.POST, "/reviews/**").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/reviews/**").hasRole("STUDENT")

                        // управление предметами — только ADMIN
                        .requestMatchers(HttpMethod.POST, "/subjects/**").hasRole("ADMIN")

                        // админка — только ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .exceptionHandling(eh -> eh.accessDeniedPage("/error/403"))
                .addFilterBefore(
                        jwtAuthFilter,
                        org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
