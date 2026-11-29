package com.medimap.service;

import com.medimap.dto.PharmacyDistanceDto;
import com.medimap.dto.StockRequest;
import com.medimap.entity.*;
import com.medimap.exception.ResourceNotFoundException;
import com.medimap.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class PharmacyService {
    private final PharmacyRepository pharmacies;
    private final MedicineRepository medicines;
    private final StockRepository stocks;
    private final AccountService account;

    // Constructor injection (dependency injection)
    public PharmacyService(PharmacyRepository pharmacies, MedicineRepository medicines, StockRepository stocks, AccountService account) {
        this.pharmacies = pharmacies; this.medicines = medicines; this.stocks = stocks; this.account = account;
    }

    @Transactional(readOnly = true)
    public List<Pharmacy> findAll() { return pharmacies.findAll(); }

    @Transactional(readOnly = true)
    public Pharmacy findById(Long id) {
        return pharmacies.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pharmacy " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<PharmacyDistanceDto> nearby(double lat, double lng, double radiusKm) {
        return pharmacies.findByApprovedTrue().stream()
                .map(p -> PharmacyDistanceDto.of(p, GeoUtil.round1(GeoUtil.distanceKm(lat, lng, p.getLatitude(), p.getLongitude()))))
                .filter(d -> d.distanceKm() <= radiusKm)
                .sorted(Comparator.comparingDouble(PharmacyDistanceDto::distanceKm))
                .toList();
    }

    public Pharmacy create(Pharmacy p) { p.setId(null); return pharmacies.save(p); }

    public Pharmacy update(Long id, Pharmacy in) {
        Pharmacy p = findById(id);
        p.setName(in.getName()); p.setAddress(in.getAddress()); p.setPhone(in.getPhone());
        p.setOpenHours(in.getOpenHours()); p.setLatitude(in.getLatitude()); p.setLongitude(in.getLongitude());
        return pharmacies.save(p);
    }

    public void delete(Long id) { pharmacies.delete(findById(id)); }

    /** Create or update how much of a medicine a pharmacy holds. */
    public Stock setStock(Long pharmacyId, StockRequest req) {
        Pharmacy p = findById(pharmacyId);
        Medicine m = medicines.findById(req.medicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine " + req.medicineId() + " not found"));
        Stock s = stocks.findByPharmacyIdAndMedicineId(pharmacyId, m.getId()).orElseGet(() -> new Stock(p, m, 0, req.price()));
        int before = s.getQuantity();
        s.setQuantity(req.quantity());
        s.setPrice(req.price());
        Stock saved = stocks.save(s);
        if (before == 0 && req.quantity() > 0) account.notifySavers(m, p);
        if (req.quantity() > 0 && req.quantity() < OwnerService.LOW) account.notifyOwners(p, m);
        return saved;
    }
}
