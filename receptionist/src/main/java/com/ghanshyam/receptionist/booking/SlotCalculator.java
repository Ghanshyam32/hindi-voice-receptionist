package com.ghanshyam.receptionist.booking;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure calculation: no database, no Spring.
 * Given the opening windows of ONE day, returns every start time where the service fits.
 */
public final class SlotCalculator {

    private SlotCalculator() {
        // only static methods, so nobody needs to create an object of this class
    }

    /**
     * @param openWindows   when the shop is open that day, e.g. [10:00-13:00, 17:00-20:00]
     * @param durationMin   how long the service takes, e.g. 30
     * @param stepMin       gap between possible start times, e.g. 15
     * @param earliestStart nothing may start before this (for "today"); use LocalTime.MIN for future days
     */
    public static List<LocalTime> freeStartTimes(List<TimeWindow> openWindows,
                                                 int durationMin,
                                                 int stepMin,
                                                 LocalTime earliestStart) {
        List<LocalTime> result = new ArrayList<>();
        int earliest = minutesOfDay(earliestStart);

        for (TimeWindow window : openWindows) {
            int open = minutesOfDay(window.start());
            int close = minutesOfDay(window.end());

            // Try every start time in this window: open, open+15, open+30, ...
            for (int start = open; start + durationMin <= close; start += stepMin) {
                if (start >= earliest) {
                    result.add(LocalTime.ofSecondOfDay(start * 60L));
                }
            }
        }
        return result;
    }

    /** 10:30 → 630 (minutes since midnight) */
    private static int minutesOfDay(LocalTime time) {
        return time.toSecondOfDay() / 60;
    }
}