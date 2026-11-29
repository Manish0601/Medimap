package com.medimap.dto;

import com.medimap.entity.Pharmacy;

public record PharmacyDistanceDto(Long id, String name, String address, String phone, String openHours,
                                  Double latitude, Double longitude, double distanceKm) {
    public static PharmacyDistanceDto of(Pharmacy p, double distanceKm) {
        return new PharmacyDistanceDto(p.getId(), p.getName(), p.getAddress(), p.getPhone(),
                p.getOpenHours(), p.getLatitude(), p.getLongitude(), distanceKm);
    }
}
