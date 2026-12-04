package com.example.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class AuthApplication {

	public static void main(String[] args) {
		// PostgreSQL 16 rejects the legacy JVM zone id "Asia/Calcutta"; use the canonical one.
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
		SpringApplication.run(AuthApplication.class, args);
	}

}
