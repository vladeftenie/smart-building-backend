package com.smartbuilding.config;

import com.smartbuilding.entity.*;
import com.smartbuilding.enums.*;
import com.smartbuilding.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);
    private final UserRepository userRepository;
    private final BuildingRepository buildingRepository;
    private final RoomRepository roomRepository;
    private final DeviceRepository deviceRepository;
    private final DeviceReadingRepository readingRepository;
    private final AlertRepository alertRepository;
    private final FeedbackRepository feedbackRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            logger.info("Database already seeded, skipping...");
            return;
        }

        // Users
        User admin = userRepository.save(User.builder()
                .name("Admin").email("admin@smartbuilding.com")
                .password(passwordEncoder.encode("admin123")).role(UserRole.ADMIN).build());

        User user1 = userRepository.save(User.builder()
                .name("Ion Popescu").email("ion@example.com")
                .password(passwordEncoder.encode("password123")).role(UserRole.USER).build());

        User user2 = userRepository.save(User.builder()
                .name("Maria Ionescu").email("maria@example.com")
                .password(passwordEncoder.encode("password123")).role(UserRole.USER).build());

        // Buildings
        Building b1 = buildingRepository.save(Building.builder()
                .name("Polytechnic Building A").address("Str. Universitatii 1, Bucuresti")
                .description("Main engineering building").createdBy(admin).build());

        Building b2 = buildingRepository.save(Building.builder()
                .name("Innovation Hub").address("Bd. Iuliu Maniu 15, Bucuresti")
                .description("Research and development center").createdBy(admin).build());

        Building b3 = buildingRepository.save(Building.builder()
                .name("Student Residence Alpha").address("Str. Regie 5, Bucuresti")
                .description("Student dormitory with smart features").createdBy(user1).build());

        // Rooms - Building 1
        Room r1 = roomRepository.save(Room.builder().name("Server Room 101").floor(1).building(b1).build());
        Room r2 = roomRepository.save(Room.builder().name("Lab 201").floor(2).building(b1).build());
        Room r3 = roomRepository.save(Room.builder().name("Office 301").floor(3).building(b1).build());
        Room r4 = roomRepository.save(Room.builder().name("Conference Hall").floor(1).building(b1).build());

        // Rooms - Building 2
        Room r5 = roomRepository.save(Room.builder().name("AI Research Lab").floor(1).building(b2).build());
        Room r6 = roomRepository.save(Room.builder().name("Meeting Room A").floor(2).building(b2).build());
        Room r7 = roomRepository.save(Room.builder().name("Open Space").floor(3).building(b2).build());

        // Rooms - Building 3
        Room r8 = roomRepository.save(Room.builder().name("Room 101").floor(1).building(b3).build());
        Room r9 = roomRepository.save(Room.builder().name("Room 202").floor(2).building(b3).build());
        Room r10 = roomRepository.save(Room.builder().name("Common Area").floor(0).building(b3).build());

        // Devices
        Device d1 = deviceRepository.save(Device.builder().name("Temp Sensor T1").type(DeviceType.TEMPERATURE_SENSOR).active(true).room(r1).build());
        Device d2 = deviceRepository.save(Device.builder().name("Humidity Sensor H1").type(DeviceType.HUMIDITY_SENSOR).active(true).room(r1).build());
        Device d3 = deviceRepository.save(Device.builder().name("Motion Detector M1").type(DeviceType.MOTION_SENSOR).active(true).room(r2).build());
        Device d4 = deviceRepository.save(Device.builder().name("Smoke Detector S1").type(DeviceType.SMOKE_DETECTOR).active(true).room(r3).build());
        Device d5 = deviceRepository.save(Device.builder().name("Camera C1").type(DeviceType.CAMERA).active(false).room(r4).build());
        Device d6 = deviceRepository.save(Device.builder().name("Thermostat TH1").type(DeviceType.THERMOSTAT).active(true).room(r5).build());
        Device d7 = deviceRepository.save(Device.builder().name("Light Sensor L1").type(DeviceType.LIGHT_SENSOR).active(true).room(r6).build());
        Device d8 = deviceRepository.save(Device.builder().name("Temp Sensor T2").type(DeviceType.TEMPERATURE_SENSOR).active(true).room(r7).build());
        Device d9 = deviceRepository.save(Device.builder().name("Motion Detector M2").type(DeviceType.MOTION_SENSOR).active(true).room(r8).build());
        Device d10 = deviceRepository.save(Device.builder().name("Humidity Sensor H2").type(DeviceType.HUMIDITY_SENSOR).active(true).room(r10).build());
        Device d11 = deviceRepository.save(Device.builder().name("Smoke Detector S2").type(DeviceType.SMOKE_DETECTOR).active(true).room(r9).build());
        Device d12 = deviceRepository.save(Device.builder().name("Camera C2").type(DeviceType.CAMERA).active(true).room(r10).build());

        // Readings
        for (int i = 0; i < 15; i++) {
            readingRepository.save(DeviceReading.builder().value(20.0 + Math.random() * 10).unit("°C")
                    .timestamp(LocalDateTime.now().minusHours(i * 2)).device(d1).build());
            readingRepository.save(DeviceReading.builder().value(40.0 + Math.random() * 30).unit("%")
                    .timestamp(LocalDateTime.now().minusHours(i * 2)).device(d2).build());
        }

        // Alerts
        alertRepository.save(Alert.builder().message("Temperature exceeds 30°C in Server Room!")
                .severity(AlertSeverity.HIGH).resolved(false).device(d1).user(admin).build());
        alertRepository.save(Alert.builder().message("Motion detected after hours in Lab 201")
                .severity(AlertSeverity.MEDIUM).resolved(false).device(d3).user(admin).build());
        alertRepository.save(Alert.builder().message("Smoke detected in Office 301")
                .severity(AlertSeverity.CRITICAL).resolved(false).device(d4).user(admin).build());
        alertRepository.save(Alert.builder().message("Camera C1 offline")
                .severity(AlertSeverity.LOW).resolved(true).device(d5).user(user1).build());
        alertRepository.save(Alert.builder().message("High humidity in Common Area")
                .severity(AlertSeverity.MEDIUM).resolved(false).device(d10).user(user2).build());

        // Feedback
        feedbackRepository.save(Feedback.builder().rating(5).category(FeedbackCategory.GENERAL)
                .anonymous(false).comment("Great platform, very intuitive!").user(admin).build());
        feedbackRepository.save(Feedback.builder().rating(4).category(FeedbackCategory.FEATURE_REQUEST)
                .anonymous(false).comment("Would love to see real-time charts for sensor data.").user(user1).build());
        feedbackRepository.save(Feedback.builder().rating(3).category(FeedbackCategory.BUG_REPORT)
                .anonymous(true).comment("Alert notifications sometimes arrive late.").user(user2).build());
        feedbackRepository.save(Feedback.builder().rating(5).category(FeedbackCategory.USABILITY)
                .anonymous(false).comment("The dashboard is clean and easy to use.").user(user1).build());
        feedbackRepository.save(Feedback.builder().rating(2).category(FeedbackCategory.PERFORMANCE)
                .anonymous(true).comment("Loading times could be improved.").user(user2).build());

        logger.info("Database seeded with sample data!");
    }
}