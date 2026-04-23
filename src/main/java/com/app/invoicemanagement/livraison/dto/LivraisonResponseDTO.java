package com.app.invoicemanagement.livraison.dto;

import com.app.invoicemanagement.livraison.model.enums.LivraisonStatus;

import java.time.LocalDate;

public record LivraisonResponseDTO(
    Long id,
    String bonLivraisonNumber,
    Long invoiceId,
    String invoiceNumber,
    String clientName,
    LocalDate dateEmission,
    LocalDate dateLivraison,
    LivraisonStatus status
) {}
