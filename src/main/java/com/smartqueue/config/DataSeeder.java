package com.smartqueue.config;

import com.smartqueue.dto.CreateTokenRequest;
import com.smartqueue.model.PriorityLevel;
import com.smartqueue.model.QueueCounter;
import com.smartqueue.repository.QueueCounterRepository;
import com.smartqueue.service.TokenService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(QueueCounterRepository queueCounterRepository, TokenService tokenService) {
        return args -> {
            if (queueCounterRepository.count() > 0) {
                return;
            }

            queueCounterRepository.save(buildQueue("HOSP-GEN", "General Consultation Counter", 8));
            queueCounterRepository.save(buildQueue("HOSP-VIP", "VIP Counter", 6));
            queueCounterRepository.save(buildQueue("HOSP-LAB", "Laboratory Counter", 5));

            tokenService.createToken(buildRequest("John Carter", "+911111111111", "john@example.com", "HOSP-GEN", PriorityLevel.NORMAL));
            tokenService.createToken(buildRequest("Priya Sharma", "+912222222222", "priya@example.com", "HOSP-GEN", PriorityLevel.VIP));
            tokenService.createToken(buildRequest("Emergency Case", "+913333333333", "emergency@example.com", "HOSP-GEN", PriorityLevel.EMERGENCY));
        };
    }

    private QueueCounter buildQueue(String code, String displayName, int averageServiceTimeMinutes) {
        QueueCounter queueCounter = new QueueCounter();
        queueCounter.setCode(code);
        queueCounter.setDisplayName(displayName);
        queueCounter.setAverageServiceTimeMinutes(averageServiceTimeMinutes);
        queueCounter.setNextQueueNumber(1);
        queueCounter.setCurrentServingNumber(0);
        return queueCounter;
    }

    private CreateTokenRequest buildRequest(String fullName, String phoneNumber, String email, String queueCode, PriorityLevel priority) {
        CreateTokenRequest request = new CreateTokenRequest();
        request.setFullName(fullName);
        request.setPhoneNumber(phoneNumber);
        request.setEmail(email);
        request.setQueueCode(queueCode);
        request.setPriority(priority);
        return request;
    }
}
