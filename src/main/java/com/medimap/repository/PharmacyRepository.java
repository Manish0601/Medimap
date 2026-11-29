package com.medimap.repository;

import com.medimap.entity.Pharmacy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> {
    List<Pharmacy> findByApprovedTrue();
    List<Pharmacy> findByApprovedFalse();
    long countByApprovedFalse();
}
