package com.medimap.service;

import com.medimap.dto.InventoryRequest;
import com.medimap.dto.StockRequest;
import com.medimap.entity.*;
import com.medimap.exception.ApiException;
import com.medimap.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional
public class OwnerService {
    public static final int LOW = 20;   // below this many units a medicine counts as "low stock"
    private final StockRepository stocks;
    private final MedicineRepository medicines;
    private final PharmacyService pharmacyService;

    public OwnerService(StockRepository stocks, MedicineRepository medicines, PharmacyService pharmacyService) {
        this.stocks = stocks; this.medicines = medicines; this.pharmacyService = pharmacyService;
    }

    public record Row(Long medicineId, String name, int quantity, BigDecimal price) {}

    private Long pharmacyId(User u) {
        if (u.getPharmacyId() == null) throw new ApiException(HttpStatus.NOT_FOUND, "No pharmacy is linked to this account");
        return u.getPharmacyId();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard(User u) {
        Pharmacy p = pharmacyService.findById(pharmacyId(u));
        List<Row> rows = stocks.findInventory(p.getId()).stream()
                .map(s -> new Row(s.getMedicine().getId(), s.getMedicine().getName(), s.getQuantity(), s.getPrice())).toList();
        long out = rows.stream().filter(r -> r.quantity() == 0).count();
        long low = rows.stream().filter(r -> r.quantity() > 0 && r.quantity() < LOW).count();
        return Map.of("pharmacy", p, "total", rows.size(), "inStock", rows.size() - out - low,
                "lowStock", low, "outOfStock", out, "inventory", rows);
    }

    /** Add a medicine to this pharmacy's shelf, or update its quantity/price if it is already there. */
    public Row saveItem(User u, InventoryRequest r) {
        Medicine m = medicines.findByNameIgnoreCase(r.name().trim()).orElseGet(() -> {
            Medicine nm = new Medicine(r.name().trim(), "General", r.composition(), r.uses(), null);
            return medicines.save(nm);
        });
        Stock s = pharmacyService.setStock(pharmacyId(u), new StockRequest(m.getId(), r.quantity(), r.price()));
        return new Row(m.getId(), m.getName(), s.getQuantity(), s.getPrice());
    }
}
