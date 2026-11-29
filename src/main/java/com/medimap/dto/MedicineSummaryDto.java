package com.medimap.dto;

import java.math.BigDecimal;

public record MedicineSummaryDto(Long id, String name, String category, String composition, String uses, String dosage,
                                 boolean available, BigDecimal minPrice, int pharmacyCount) {}
