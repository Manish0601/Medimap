package com.medimap.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "saved_medicines", uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "medicineId"}))
public class SavedMedicine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long medicineId;

    public SavedMedicine() {}
    public SavedMedicine(Long userId, Long medicineId) { this.userId = userId; this.medicineId = medicineId; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }
}
