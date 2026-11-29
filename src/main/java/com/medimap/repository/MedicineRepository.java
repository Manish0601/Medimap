package com.medimap.repository;

import com.medimap.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByNameContainingIgnoreCaseOrderByName(String name);
    Optional<Medicine> findByNameIgnoreCase(String name);
}
