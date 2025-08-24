package com.fracs.access_management_service.configs;

import java.time.ZoneId;
import java.util.TimeZone;

import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * Configuration class to set the default timezone for the entire application
 * This ensures all LocalDate.now(), LocalTime.now(), LocalDateTime.now() calls
 * use Vietnam timezone (Asia/Ho_Chi_Minh - GMT+7)
 */
@Configuration
public class TimezoneConfig {

  @PostConstruct
  public void init() {
    // Set the default timezone for the JVM
    TimeZone.setDefault(TimeZone.getTimeZone(ZoneId.of("Asia/Ho_Chi_Minh")));

    // Log the timezone setting for confirmation
    System.out.println("Application timezone set to: " + TimeZone.getDefault().getID());
    System.out.println("Current time in Vietnam: " + java.time.LocalDateTime.now());
  }
}
