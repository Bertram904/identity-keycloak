package com.embedded.smartlocker.modules.telemetry.entity;

import com.embedded.smartlocker.modules.locker.entity.Station;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Append-only table for continuous IoT telemetry data (Health Check). Stores periodic metrics sent
 * by the ESP32 hardware via MQTT.
 */
@Entity
@Table(
    name = "station_telemetry_logs",
    indexes = {@Index(name = "idx_telemetry_station_time", columnList = "station_id, created_at")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StationTelemetryLog {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  UUID id;

  // Relates to the main ESP32 Controller
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "station_id", nullable = false)
  Station station;

  // Temperature inside the station (e.g., from DHT11/DHT22 sensor)
  @Column(name = "temperature")
  Float temperature;

  // Humidity inside the station
  @Column(name = "humidity")
  Float humidity;

  // Received Signal Strength Indicator (WiFi signal strength of the ESP32)
  // Very important to know if the locker is going offline due to bad WiFi
  @Column(name = "wifi_rssi")
  Integer wifiRssi;

  // How long the ESP32 has been running continuously without crashing (in seconds)
  @Column(name = "uptime_seconds")
  Long uptimeSeconds;

  // The exact time the server received this metric
  @CreationTimestamp
  @Column(name = "created_at", updatable = false)
  LocalDateTime createdAt;
}
