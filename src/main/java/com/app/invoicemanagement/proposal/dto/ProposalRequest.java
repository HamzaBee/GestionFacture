package com.app.invoicemanagement.proposal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProposalRequest {

    // ── Proposal Header ─────────────────────────────
    /** Proposal number (e.g., "DV 2610-0904") */
    private String proposalNumber;
    /** Proposal date (e.g., "13/04/2026") */
    private String proposalDate;
    /** Validity end date (e.g., "23/04/2026") */
    private String validityDate;
    /** Client code (e.g., "H.S 2609_0904") */
    private String clientCode;
    /** DOVIS number (e.g., "2614") */
    private String dovisNumber;

    // ── Client Info ─────────────────────────────────
    /** Client/residence name (e.g., "RESIDENCE LES JARDINS DE BOUZNIKA JHA 2") */
    private String clientName;
    /** Client address/city (e.g., "BOUZNIKA") */
    private String clientAddress;

    // ── Service Items (table rows with pricing) ─────
    private List<ProposalItem> items;

    // ── Additional Notes (shown in table, no pricing) ─
    /** Frequency / preventive notes / product info */
    private String additionalNotes;

    // ── Payment Terms ───────────────────────────────
    /** e.g., "chèque au virement ou bien en espèce" */
    private String paymentMethod;
    /** e.g., "à la fin de chaque passage" */
    private String paymentTiming;
}
