package com.medimap.controller;

import com.medimap.entity.Notification;
import com.medimap.service.AccountService;
import com.medimap.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AccountController {
    private final AuthService auth;
    private final AccountService account;
    public AccountController(AuthService auth, AccountService account) { this.auth = auth; this.account = account; }

    @GetMapping("/me/dashboard")
    public Map<String, Object> dashboard(HttpServletRequest req) { return account.dashboard(auth.require(req).getId()); }

    @GetMapping("/me/saved")
    public List<Long> saved(HttpServletRequest req) { return account.savedIds(auth.require(req).getId()); }

    @PostMapping("/me/saved/{medicineId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(HttpServletRequest req, @PathVariable Long medicineId) { account.save(auth.require(req).getId(), medicineId); }

    @DeleteMapping("/me/saved/{medicineId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsave(HttpServletRequest req, @PathVariable Long medicineId) { account.unsave(auth.require(req).getId(), medicineId); }

    @GetMapping("/notifications")
    public List<Notification> notifications(HttpServletRequest req) { return account.notificationsFor(auth.require(req).getId()); }

    @PostMapping("/notifications/read-all") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAll(HttpServletRequest req) { account.markAllRead(auth.require(req).getId()); }
}
