package com.app.invoicemanagement.proposal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttestationRequest {
    private String invoiceNumber;
    private String raisonSociale;
    private BigDecimal amount;
    private String category;
    private String paymentDate;
    private String todayDate;
}
