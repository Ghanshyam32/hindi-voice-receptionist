package com.ghanshyam.receptionist.notify;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class HindiDateTime {

    // Java already knows Hindi weekday and month names: "सोमवार 21 दिसंबर"
    private static final DateTimeFormatter DAY_DATE =
            DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.forLanguageTag("hi"));

    private HindiDateTime() {
    }

    public static String format(OffsetDateTime time, String timezone) {
        ZonedDateTime t = time.atZoneSameInstant(ZoneId.of(timezone));   // shop's local time

        int hour = t.getHour();
        String partOfDay =
                hour < 12 ? "सुबह" :      // morning
                hour < 16 ? "दोपहर" :     // afternoon
                hour < 19 ? "शाम" :       // evening
                            "रात";        // night

        int hour12 = hour % 12 == 0 ? 12 : hour % 12;   // 18 → 6
        String clock = hour12 + ":" + String.format("%02d", t.getMinute());

        return DAY_DATE.format(t) + ", " + partOfDay + " " + clock + " बजे";
    }
}