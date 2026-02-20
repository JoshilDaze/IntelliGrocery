package com.intelligrocery.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Utility for generating unique, human-readable order reference numbers.
 * Format: IG-YYYYMMDD-XXXXXXXX (e.g., IG-20240315-A4F7B2C1)
 */
public final class OrderReferenceGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private OrderReferenceGenerator() {}

    public static String generate() {
        String date = LocalDateTime.now().format(DATE_FORMAT);
        String random = generateRandomSuffix(8);
        return "IG-" + date + "-" + random;
    }

    private static String generateRandomSuffix(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(ThreadLocalRandom.current().nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
