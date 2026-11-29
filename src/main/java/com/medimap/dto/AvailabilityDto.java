package com.medimap.dto;

import java.math.BigDecimal;

public record AvailabilityDto(Long pharmacyId, String pharmacyName, String address, String phone,
                              String openHours, Double latitude, Double longitude,
                              String medicine, int quantity, BigDecimal price, double distanceKm) {}
