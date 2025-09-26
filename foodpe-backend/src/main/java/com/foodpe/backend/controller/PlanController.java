package com.foodpe.backend.controller;

import com.foodpe.backend.dto.PlanRequestDTO;
import com.foodpe.backend.dto.PlanResponseDTO;
import com.foodpe.backend.service.PlanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    // Create new plan (Admin only)
    @PostMapping
    public ResponseEntity<PlanResponseDTO> createPlan(@RequestBody PlanRequestDTO dto) {
        return ResponseEntity.ok(planService.createPlan(dto));
    }

    // Get all active plans (Public)
    @GetMapping
    public ResponseEntity<List<PlanResponseDTO>> getActivePlans() {
        return ResponseEntity.ok(planService.getActivePlans());
    }

    // Get single plan by id (Public)
    @GetMapping("/{id}")
    public ResponseEntity<PlanResponseDTO> getPlanById(@PathVariable Long id) {
        return ResponseEntity.ok(planService.getPlanById(id));
    }

    // Update plan (Admin only)
    @PutMapping("/{id}")
    public ResponseEntity<PlanResponseDTO> updatePlan(
            @PathVariable Long id,
            @RequestBody PlanRequestDTO dto
    ) {
        return ResponseEntity.ok(planService.updatePlan(id, dto));
    }

    // Soft delete plan (Admin only)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePlan(@PathVariable Long id) {
        planService.deletePlan(id);
        return ResponseEntity.ok("Plan deactivated successfully");
    }
}
