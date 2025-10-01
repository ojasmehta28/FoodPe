package com.foodpe.backend.config;

import com.foodpe.backend.model.Plan;
import com.foodpe.backend.repository.PlanRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PlanSeeder implements CommandLineRunner {

    private final PlanRepository planRepository;

    public PlanSeeder(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Monthly (30 days, 25 meals)
        if (planRepository.findByName("Monthly-25").isEmpty()) {
            Plan monthly = new Plan("Monthly-25", BigDecimal.valueOf(2500.00), 30, 25);
            planRepository.save(monthly);
        }

        // Quarterly (90 days, 80 meals)
        if (planRepository.findByName("Quarterly-80").isEmpty()) {
            Plan quarterly = new Plan("Quarterly-80", BigDecimal.valueOf(1400.00), 90, 80);
            planRepository.save(quarterly);
        }

        // Weekly (7 days, 6 meals)
        if (planRepository.findByName("Weekly-6").isEmpty()) {
            Plan weekly = new Plan("Weekly-6", BigDecimal.valueOf(600.00), 7, 5);
            planRepository.save(weekly);
        }
    }
}
