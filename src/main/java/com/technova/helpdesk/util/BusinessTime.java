package com.technova.helpdesk.util;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class BusinessTime {
    private static final LocalTime START = LocalTime.of(9, 0);
    private static final LocalTime END = LocalTime.of(17, 0);

    private BusinessTime() {
    }

    public static LocalDateTime addWorkingHours(LocalDateTime start, BigDecimal hours) {
        if (start == null || hours == null || hours.signum() < 0) {
            throw new IllegalArgumentException("Start time and a non-negative estimate are required.");
        }
        long remainingMinutes = hours.multiply(BigDecimal.valueOf(60))
                .setScale(0, java.math.RoundingMode.CEILING).longValueExact();
        LocalDateTime cursor = nextWorkingTime(start);
        while (remainingMinutes > 0) {
            long availableMinutes = java.time.Duration.between(cursor, cursor.toLocalDate().atTime(END)).toMinutes();
            if (availableMinutes <= 0) {
                cursor = nextWorkingTime(cursor.toLocalDate().plusDays(1).atStartOfDay());
                continue;
            }
            long consumed = Math.min(availableMinutes, remainingMinutes);
            cursor = cursor.plusMinutes(consumed);
            remainingMinutes -= consumed;
            if (remainingMinutes > 0) {
                cursor = nextWorkingTime(cursor.toLocalDate().plusDays(1).atStartOfDay());
            }
        }
        return cursor;
    }

    private static LocalDateTime nextWorkingTime(LocalDateTime value) {
        LocalDate date = value.toLocalDate();
        LocalTime time = value.toLocalTime();
        while (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            date = date.plusDays(1);
        }
        if (time.isBefore(START)) {
            return date.atTime(START);
        }
        if (!time.isBefore(END)) {
            date = date.plusDays(1);
            while (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                date = date.plusDays(1);
            }
            return date.atTime(START);
        }
        return LocalDateTime.of(date, time);
    }
}
