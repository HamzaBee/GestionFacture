package com.app.invoicemanagement.livraison.dto;

import com.app.invoicemanagement.livraison.model.enums.LivraisonStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LivraisonSearchCriteria {
    private String clientName;
    private LocalDate startDate;
    private LocalDate endDate;
    private LivraisonStatus status;
}
