package com.app.invoicemanagement.proposal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LivraisonPdfRequest {
    private String bonLivraisonNumber;
    private String clientName;
    private String invoiceNumber;
    private String dateEmission;
    private String dateLivraison;
    private String status;
    private String todayDate;
}
