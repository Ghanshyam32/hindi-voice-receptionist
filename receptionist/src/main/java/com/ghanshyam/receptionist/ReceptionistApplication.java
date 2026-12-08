package com.ghanshyam.receptionist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class ReceptionistApplication {

	public static void main(String[] args) {
		// Use the correct, current name for India's timezone.
		// Windows gives the old name "Asia/Calcutta", which PostgreSQL rejects.
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
		SpringApplication.run(ReceptionistApplication.class, args);
	}

}
