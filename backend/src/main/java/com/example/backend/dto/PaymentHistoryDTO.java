package com.example.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentHistoryDTO {
    private String orderId;
    private String planId;
    private Integer amount;
    private String currency;
    private Integer creditsAdded;
    private String status;
    private Instant transactionDate;

}
