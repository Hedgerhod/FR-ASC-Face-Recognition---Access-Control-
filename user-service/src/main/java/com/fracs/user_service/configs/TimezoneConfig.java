package com.fracs.user_service.configs;

import java.time.ZoneId;
import java.util.TimeZone;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * Configuration class to set the default timezone for the entire application
 * This ensures all LocalDate.now(), LocalTime.now(), LocalDateTime.now() calls
 * use Vietnam timezone (Asia/Ho_Chi_Minh - GMT+7)
 */
@Configuration
public class TimezoneConfig {

  private static final Logger log = LoggerFactory.getLogger(TimezoneConfig.class);

  @PostConstruct
  public void init() {
    // Set the default timezone for the JVM
    TimeZone.setDefault(TimeZone.getTimeZone(ZoneId.of("Asia/Ho_Chi_Minh")));

    // Log the timezone setting for confirmation
    log.info("Application timezone set to: {}", TimeZone.getDefault().getID());
  }
}
