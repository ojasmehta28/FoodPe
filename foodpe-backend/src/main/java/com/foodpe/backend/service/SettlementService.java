package com.foodpe.backend.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class SettlementService {

    // Manual trigger via controller (create controller later)
    public void runSettlementNow() {
        // 1) aggregate earnings per restaurant (orders since last settlement)
        // 2) create settlement records
        // 3) mark orders as settled
        // 4) prepare payout amounts for restaurant (net of commission)
        // Implementation pending: needs business rules & payout details
    }

    // Example cron: run daily at 2am — just placeholder; enable when ready
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduledSettlement() {
        // call runSettlementNow() once rules are ready
    }
}
