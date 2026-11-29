package com.medimap.controller;

import com.medimap.dto.PharmacyDistanceDto;
import com.medimap.dto.StockRequest;
import com.medimap.entity.*;
import com.medimap.exception.ApiException;
import com.medimap.service.AuthService;
import com.medimap.service.PharmacyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pharmacies")
public class PharmacyController {
    private final PharmacyService service;
    private final AuthService auth;
    public PharmacyController(PharmacyService service, AuthService auth) { this.service = service; this.auth = auth; }

    @GetMapping
    public List<Pharmacy> all() { return service.findAll(); }

    @GetMapping("/nearby")
    public List<PharmacyDistanceDto> nearby(@RequestParam double lat, @RequestParam double lng,
                                            @RequestParam(defaultValue = "5") double radiusKm) {
        return service.nearby(lat, lng, radiusKm);
    }

    @GetMapping("/{id}")
    public Pharmacy one(@PathVariable Long id) { return service.findById(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Pharmacy create(HttpServletRequest req, @Valid @RequestBody Pharmacy p) { auth.require(req, Role.ADMIN); return service.create(p); }

    @PutMapping("/{id}")
    public Pharmacy update(HttpServletRequest req, @PathVariable Long id, @Valid @RequestBody Pharmacy p) { auth.require(req, Role.ADMIN); return service.update(id, p); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(HttpServletRequest req, @PathVariable Long id) { auth.require(req, Role.ADMIN); service.delete(id); }

    @PutMapping("/{id}/stock")
    public Map<String, Object> setStock(HttpServletRequest req, @PathVariable Long id, @Valid @RequestBody StockRequest body) {
        User u = auth.require(req, Role.ADMIN, Role.PHARMACY);
        if (u.getRole() == Role.PHARMACY && !id.equals(u.getPharmacyId()))
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only manage your own pharmacy");
        Stock s = service.setStock(id, body);
        return Map.of("pharmacyId", id, "medicineId", body.medicineId(), "quantity", s.getQuantity(), "price", s.getPrice());
    }
}
