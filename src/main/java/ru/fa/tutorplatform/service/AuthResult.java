package ru.fa.tutorplatform.service;

import ru.fa.tutorplatform.domain.Role;

public record AuthResult(String token, Role role) {}
