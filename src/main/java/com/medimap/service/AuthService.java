package com.medimap.service;

import com.medimap.dto.AuthDtos.*;
import com.medimap.entity.*;
import com.medimap.exception.ApiException;
import com.medimap.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.UUID;

@Service
@Transactional
public class AuthService {
    private final UserRepository users;
    private final AccountService account;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository users, AccountService account) { this.users = users; this.account = account; }

    public String hash(String raw) { return encoder.encode(raw); }

    public SessionDto register(RegisterRequest r) {
        if (users.findByEmailIgnoreCase(r.email().trim()).isPresent())
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(r.email().trim().toLowerCase());
        u.setPasswordHash(encoder.encode(r.password()));
        users.save(u);
        account.notify(u.getId(), "SUCCESS", "Welcome to MediMap! Search for a medicine to get started.");
        return session(u);
    }

    public SessionDto login(LoginRequest r) {
        User u = users.findByEmailIgnoreCase(r.email().trim())
                .filter(x -> encoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return session(u);
    }

    private SessionDto session(User u) {
        u.setToken(UUID.randomUUID().toString());
        users.save(u);
        return new SessionDto(u.getToken(), UserDto.of(u));
    }

    /** The signed-in user for this request, or null. */
    @Transactional(readOnly = true)
    public User current(HttpServletRequest req) {
        String h = req.getHeader("Authorization");
        if (h == null || !h.startsWith("Bearer ")) return null;
        return users.findByToken(h.substring(7)).orElse(null);
    }

    /** Requires a signed-in user with one of the given roles (any role if none given). */
    public User require(HttpServletRequest req, Role... roles) {
        User u = current(req);
        if (u == null) throw new ApiException(HttpStatus.UNAUTHORIZED, "Please log in to continue");
        if (roles.length > 0 && !Arrays.asList(roles).contains(u.getRole()))
            throw new ApiException(HttpStatus.FORBIDDEN, "You don’t have access to this page");
        return u;
    }
}
