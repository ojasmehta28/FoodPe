package com.foodpe.backend.service;

import com.foodpe.backend.dto.PlanRequestDTO;
import com.foodpe.backend.dto.PlanResponseDTO;
import com.foodpe.backend.model.Plan;
import com.foodpe.backend.repository.PlanRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlanService {

    private final PlanRepository planRepository;

    public PlanService(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    // Create a new plan
    public PlanResponseDTO createPlan(PlanRequestDTO dto) {
        if (planRepository.findByName(dto.getName()).isPresent()) {
            throw new RuntimeException("Plan with name already exists: " + dto.getName());
        }

        // Option 1: Using default constructor and setters
        Plan plan = new Plan();
        plan.setName(dto.getName());
        plan.setPrice(dto.getPrice());
        plan.setDurationInDays(dto.getDurationInDays());
        plan.setMealCount(dto.getMealCount());
        plan.setIsActive(true);
        
        return new PlanResponseDTO(planRepository.save(plan));
        
        // Option 2: If constructor with all parameters:
        // Plan plan = new Plan(dto.getName(), dto.getPrice(), dto.getDurationInDays(), dto.getMealCount());
        // plan.setIsActive(true);
        // return new PlanResponseDTO(planRepository.save(plan));
    }

    // Get all active plans
    public List<PlanResponseDTO> getActivePlans() {
        return planRepository.findAll().stream()
                .filter(Plan::getIsActive)
                .map(PlanResponseDTO::new)
                .collect(Collectors.toList());
    }

    // Get plan by ID
    public PlanResponseDTO getPlanById(Long id) {
        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found with id: " + id));
        return new PlanResponseDTO(plan);
    }

    // Update plan
    public PlanResponseDTO updatePlan(Long id, PlanRequestDTO dto) {
        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found with id: " + id));

        plan.setName(dto.getName());
        plan.setPrice(dto.getPrice());
        plan.setDurationInDays(dto.getDurationInDays());
        plan.setMealCount(dto.getMealCount());

        return new PlanResponseDTO(planRepository.save(plan));
    }

    // Soft delete plan
    public void deletePlan(Long id) {
        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found with id: " + id));
        plan.setIsActive(false);
        planRepository.save(plan);
    }
}