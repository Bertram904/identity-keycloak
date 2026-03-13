package com.embedded.smartlocker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class SmartlockerApplication {

  public static void main(String[] args) {
    SpringApplication.run(SmartlockerApplication.class, args);
  }
}
