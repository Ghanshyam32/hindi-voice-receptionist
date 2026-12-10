package com.ghanshyam.receptionist.boking;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.util.List;

import com.ghanshyam.receptionist.booking.SlotCalculator;
import com.ghanshyam.receptionist.booking.TimeWindow;
import org.junit.jupiter.api.Test;

class SlotCalculatorTest {

    // Small helper so the tests are short to read: t("10:30") instead of LocalTime.of(10, 30)
    private static LocalTime t(String time) {
        return LocalTime.parse(time);
    }

    @Test
    void morningWindow_30minService_givesSlotsUntilItStillFitsBeforeClosing() {
        List<TimeWindow> open = List.of(new TimeWindow(t("10:00"), t("13:00")));

        List<LocalTime> slots = SlotCalculator.freeStartTimes(open, 30, 15, LocalTime.MIN);

        assertThat(slots).first().isEqualTo(t("10:00"));
        assertThat(slots).last().isEqualTo(t("12:30"));   // 12:30 + 30 min = 13:00, still fits
        assertThat(slots).doesNotContain(t("12:45"));     // would end 13:15, after closing
    }

    @Test
    void splitDay_noSlotRunsIntoTheLunchBreak() {
        List<TimeWindow> open = List.of(
                new TimeWindow(t("10:00"), t("13:00")),
                new TimeWindow(t("17:00"), t("20:00")));

        List<LocalTime> slots = SlotCalculator.freeStartTimes(open, 45, 15, LocalTime.MIN);

        assertThat(slots).contains(t("12:15"));           // ends exactly 13:00
        assertThat(slots).doesNotContain(t("12:30"));     // would end 13:15, during the break
        assertThat(slots).contains(t("17:00"));           // evening window works too
    }

    @Test
    void today_pastTimesAreRemoved() {
        List<TimeWindow> open = List.of(new TimeWindow(t("10:00"), t("13:00")));

        // Pretend it's now 11:10, so nothing should start before that
        List<LocalTime> slots = SlotCalculator.freeStartTimes(open, 30, 15, t("11:10"));

        assertThat(slots).first().isEqualTo(t("11:15"));
    }

    @Test
    void serviceLongerThanWindow_givesNoSlots() {
        List<TimeWindow> open = List.of(new TimeWindow(t("10:00"), t("10:30")));

        List<LocalTime> slots = SlotCalculator.freeStartTimes(open, 60, 15, LocalTime.MIN);

        assertThat(slots).isEmpty();
    }
}