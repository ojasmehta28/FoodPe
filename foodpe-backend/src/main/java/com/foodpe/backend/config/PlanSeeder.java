package com.foodpe.backend.config;

import com.foodpe.backend.model.Plan;
import com.foodpe.backend.repository.PlanRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class PlanSeeder {

    @Bean
    CommandLineRunner initPlans(PlanRepository planRepository) {
        return args -> {
            if (planRepository.count() == 0) {
                // mealCount is set equal to durationInDays (1 meal/day).
                Plan weekly = new Plan("Weekly", BigDecimal.valueOf(700), 7, 7);
                Plan monthly = new Plan("Monthly", BigDecimal.valueOf(1500), 30, 30);
                Plan quarterly = new Plan("Quarterly", BigDecimal.valueOf(4000), 90, 90);
                

                planRepository.saveAll(List.of(weekly, monthly, quarterly));
                System.out.println("✅ Default subscription plans created");
            } else {
                System.out.println("ℹ️ Plans already exist, skipping seeding.");
            }
        };
    }
}