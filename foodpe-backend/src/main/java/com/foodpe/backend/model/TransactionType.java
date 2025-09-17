package com.foodpe.backend.model;

public enum TransactionType {
    CREDIT,   // money added
    DEBIT,    // money deducted
    REFUND    // 👈 add this for subscription cancellation refunds
}
