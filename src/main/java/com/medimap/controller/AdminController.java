package com.medimap.controller;

import com.medimap.entity.Pharmacy;
import com.medimap.entity.Role;
import com.medimap.service.AdminService;
import com.medimap.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AuthService auth;
    private final AdminService admin;
    public AdminController(AuthService auth, AdminService admin) { this.auth = auth; this.admin = admin; }

    @GetMapping("/stats")
    public Map<String, Object> stats(HttpServletRequest req) { auth.require(req, Role.ADMIN); return admin.stats(); }

    @GetMapping("/pending")
    public List<Pharmacy> pending(HttpServletRequest req) { auth.require(req, Role.ADMIN); return admin.pending(); }

    @PostMapping("/pharmacies/{id}/approve") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approve(HttpServletRequest req, @PathVariable Long id) { auth.require(req, Role.ADMIN); admin.approve(id); }
}
