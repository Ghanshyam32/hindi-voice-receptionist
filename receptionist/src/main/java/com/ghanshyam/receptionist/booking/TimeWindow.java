package com.ghanshyam.receptionist.booking;

import java.time.LocalTime;

public record TimeWindow(LocalTime start, LocalTime end) {
}