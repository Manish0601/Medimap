package com.medimap.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity @Table(name = "medicines")
public class Medicine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(nullable = false, unique = true)
    private String name;
    private String category;
    @Column(length = 500)
    private String composition;
    @Column(length = 500)
    private String uses;
    @Column(length = 500)
    private String dosage;

    public Medicine() {}
    public Medicine(String name, String category, String composition, String uses, String dosage) {
        this.name = name; this.category = category; this.composition = composition; this.uses = uses; this.dosage = dosage;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getComposition() { return composition; }
    public void setComposition(String composition) { this.composition = composition; }
    public String getUses() { return uses; }
    public void setUses(String uses) { this.uses = uses; }
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
}
