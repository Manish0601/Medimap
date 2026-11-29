package com.medimap.repository;

import com.medimap.entity.SavedMedicine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SavedMedicineRepository extends JpaRepository<SavedMedicine, Long> {
    List<SavedMedicine> findByUserId(Long userId);
    List<SavedMedicine> findByMedicineId(Long medicineId);
    boolean existsByUserIdAndMedicineId(Long userId, Long medicineId);
    void deleteByUserIdAndMedicineId(Long userId, Long medicineId);
}
