package com.ytt.sports;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableScheduling
public class SportsBookingApplication {
  public static void main(String[] args) {
    SpringApplication.run(SportsBookingApplication.class, args);
  }
}
