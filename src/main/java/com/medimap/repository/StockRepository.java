package com.medimap.repository;

import com.medimap.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface StockRepository extends JpaRepository<Stock, Long> {

    @Query("""
           select s from Stock s join fetch s.pharmacy join fetch s.medicine
           where lower(s.medicine.name) like lower(concat('%', :name, '%')) and s.quantity > 0 and s.pharmacy.approved = true
           """)
    List<Stock> findAvailableByMedicineName(@Param("name") String name);

    @Query("select s from Stock s join fetch s.pharmacy where s.medicine.id = :mid and s.quantity > 0 and s.pharmacy.approved = true")
    List<Stock> findAvailableByMedicineId(@Param("mid") Long mid);

    @Query("select s from Stock s join fetch s.medicine where s.pharmacy.id = :pid order by s.medicine.name")
    List<Stock> findInventory(@Param("pid") Long pid);

    Optional<Stock> findByPharmacyIdAndMedicineId(Long pharmacyId, Long medicineId);
    long countByQuantity(int q);
    long countByQuantityBetween(int from, int to);
    long countByQuantityGreaterThanEqual(int q);
}
