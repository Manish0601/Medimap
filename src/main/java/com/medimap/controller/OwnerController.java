package com.medimap.controller;

import com.medimap.dto.InventoryRequest;
import com.medimap.entity.Role;
import com.medimap.service.AuthService;
import com.medimap.service.OwnerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/** Endpoints for the signed-in pharmacy owner (role PHARMACY). */
@RestController
@RequestMapping("/api/owner")
public class OwnerController {
    private final AuthService auth;
    private final OwnerService owner;
    public OwnerController(AuthService auth, OwnerService owner) { this.auth = auth; this.owner = owner; }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(HttpServletRequest req) { return owner.dashboard(auth.require(req, Role.PHARMACY)); }

    @PostMapping("/inventory")
    public OwnerService.Row saveItem(HttpServletRequest req, @Valid @RequestBody InventoryRequest body) {
        return owner.saveItem(auth.require(req, Role.PHARMACY), body);
    }
}
