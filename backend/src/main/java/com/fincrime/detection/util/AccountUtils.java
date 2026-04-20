package com.fincrime.detection.util;

import lombok.experimental.UtilityClass;

import java.util.Random;
import java.util.UUID;

/**
 * Utility helpers for generating unique identifiers.
 */
@UtilityClass
public class AccountUtils {

    private static final Random RANDOM = new Random();

    /**
     * Generates a 12-digit numeric account number.
     * Format: 10-digit random number prefixed by "AC"
     */
    public static String generateAccountNumber() {
        long number = 100000000000L + (long)(RANDOM.nextDouble() * 900000000000L);
        return "AC" + number;
    }

    /**
     * Generates a UUID-based transaction reference ID.
     */
    public static String generateReferenceId() {
        return "TXN-" + UUID.randomUUID().toString().toUpperCase().replace("-", "").substring(0, 16);
    }

    /**
     * Calculates distance in kilometres between two GPS coordinates
     * using the Haversine formula (used in location-based fraud detection).
     */
    public static double calculateDistanceKm(
        double lat1, double lon1,
        double lat2, double lon2
    ) {
        final double R = 6371.0; // Earth radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
            * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
