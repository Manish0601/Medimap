package com.medimap.service;

import com.medimap.entity.*;
import com.medimap.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AdminService {
    private final UserRepository users;
    private final PharmacyRepository pharmacies;
    private final MedicineRepository medicines;
    private final StockRepository stocks;

    public AdminService(UserRepository users, PharmacyRepository pharmacies, MedicineRepository medicines, StockRepository stocks) {
        this.users = users; this.pharmacies = pharmacies; this.medicines = medicines; this.stocks = stocks;
    }

    public Map<String, Object> stats() {
        List<User> all = users.findAll().stream().filter(u -> u.getRole() == Role.USER).toList();
        List<Map<String, Object>> growth = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {                              // cumulative users at the end of each of the last 6 months
            YearMonth ym = YearMonth.now().minusMonths(i);
            LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();
            growth.add(Map.of("month", ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                              "users", all.stream().filter(u -> u.getCreatedAt().isBefore(end)).count()));
        }
        Map<String, Object> availability = Map.of("inStock", stocks.countByQuantityGreaterThanEqual(OwnerService.LOW),
                "low", stocks.countByQuantityBetween(1, OwnerService.LOW - 1), "out", stocks.countByQuantity(0));
        return Map.of("users", all.size(), "pharmacies", pharmacies.count(), "medicines", medicines.count(),
                "pending", pharmacies.countByApprovedFalse(), "growth", growth, "availability", availability);
    }

    public List<Pharmacy> pending() { return pharmacies.findByApprovedFalse(); }

    @Transactional
    public void approve(Long id) {
        pharmacies.findById(id).ifPresent(p -> p.setApproved(true));
    }
}
