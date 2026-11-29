package com.medimap.controller;

import com.medimap.dto.AvailabilityDto;
import com.medimap.dto.MedicineSummaryDto;
import com.medimap.entity.*;
import com.medimap.service.AccountService;
import com.medimap.service.AuthService;
import com.medimap.service.MedicineService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {
    private final MedicineService service;
    private final AuthService auth;
    private final AccountService account;
    public MedicineController(MedicineService service, AuthService auth, AccountService account) {
        this.service = service; this.auth = auth; this.account = account;
    }

    @GetMapping
    public List<Medicine> list(@RequestParam(required = false) String name) { return service.search(name); }

    /** Search results for the signed-in or anonymous visitor; counts toward the user's "Medicine Searches". */
    @GetMapping("/search")
    public List<MedicineSummaryDto> search(HttpServletRequest req, @RequestParam(required = false, defaultValue = "") String name) {
        User u = auth.current(req);
        if (u != null && !name.isBlank()) account.countSearch(u.getId());
        return service.searchSummaries(name);
    }

    @GetMapping("/{id}")
    public MedicineSummaryDto one(@PathVariable Long id) { return service.summary(id); }

    @GetMapping("/availability")
    public List<AvailabilityDto> availability(@RequestParam String name, @RequestParam double lat,
                                              @RequestParam double lng, @RequestParam(defaultValue = "5") double radiusKm) {
        return service.availability(name, lat, lng, radiusKm);
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Medicine create(HttpServletRequest req, @Valid @RequestBody Medicine m) { auth.require(req, Role.ADMIN); return service.create(m); }

    @PutMapping("/{id}")
    public Medicine update(HttpServletRequest req, @PathVariable Long id, @Valid @RequestBody Medicine m) { auth.require(req, Role.ADMIN); return service.update(id, m); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(HttpServletRequest req, @PathVariable Long id) { auth.require(req, Role.ADMIN); service.delete(id); }
}
