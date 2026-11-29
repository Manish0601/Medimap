package com.medimap.service;

import com.medimap.dto.AvailabilityDto;
import com.medimap.dto.MedicineSummaryDto;
import com.medimap.entity.Medicine;
import com.medimap.entity.Stock;
import com.medimap.exception.ApiException;
import com.medimap.repository.MedicineRepository;
import com.medimap.repository.StockRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class MedicineService {
    private final MedicineRepository medicines;
    private final StockRepository stocks;

    public MedicineService(MedicineRepository medicines, StockRepository stocks) {
        this.medicines = medicines; this.stocks = stocks;
    }

    @Transactional(readOnly = true)
    public List<Medicine> search(String name) {
        return (name == null || name.isBlank()) ? medicines.findAll() : medicines.findByNameContainingIgnoreCaseOrderByName(name);
    }

    /** Search results: each medicine with whether any approved pharmacy has it and the lowest price. */
    @Transactional(readOnly = true)
    public List<MedicineSummaryDto> searchSummaries(String name) {
        return search(name).stream().map(this::summary).toList();
    }

    @Transactional(readOnly = true)
    public MedicineSummaryDto summary(Long id) {
        return summary(medicines.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Medicine not found")));
    }

    private MedicineSummaryDto summary(Medicine m) {
        List<Stock> available = stocks.findAvailableByMedicineId(m.getId());
        BigDecimal min = available.stream().map(Stock::getPrice).min(Comparator.naturalOrder()).orElse(null);
        return new MedicineSummaryDto(m.getId(), m.getName(), m.getCategory(), m.getComposition(), m.getUses(),
                m.getDosage(), !available.isEmpty(), min, available.size());
    }

    public Medicine create(Medicine m) { m.setId(null); return medicines.save(m); }

    public Medicine update(Long id, Medicine in) {
        Medicine m = medicines.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Medicine " + id + " not found"));
        m.setName(in.getName()); m.setCategory(in.getCategory());
        m.setComposition(in.getComposition()); m.setUses(in.getUses()); m.setDosage(in.getDosage());
        return medicines.save(m);
    }

    public void delete(Long id) {
        medicines.delete(medicines.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Medicine " + id + " not found")));
    }

    /** Pharmacies within radiusKm that have the medicine in stock, nearest first. */
    @Transactional(readOnly = true)
    public List<AvailabilityDto> availability(String name, double lat, double lng, double radiusKm) {
        return stocks.findAvailableByMedicineName(name).stream()
                .map(s -> new AvailabilityDto(
                        s.getPharmacy().getId(), s.getPharmacy().getName(), s.getPharmacy().getAddress(),
                        s.getPharmacy().getPhone(), s.getPharmacy().getOpenHours(),
                        s.getPharmacy().getLatitude(), s.getPharmacy().getLongitude(),
                        s.getMedicine().getName(), s.getQuantity(), s.getPrice(),
                        GeoUtil.round1(GeoUtil.distanceKm(lat, lng, s.getPharmacy().getLatitude(), s.getPharmacy().getLongitude()))))
                .filter(a -> a.distanceKm() <= radiusKm)
                .sorted(Comparator.comparingDouble(AvailabilityDto::distanceKm))
                .toList();
    }
}
