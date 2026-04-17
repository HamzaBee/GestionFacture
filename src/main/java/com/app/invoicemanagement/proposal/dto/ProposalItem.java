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
public class ProposalItem {

    /** Main description text (e.g., "Opérations de lutte contre les nuisibles...") */
    private String designation;

    /** Extended details / sub-description (multi-line, shown below designation) */
    private String details;

    /** Numeric quantity (e.g., 3 for passages, 17 for postes) */
    private Integer quantity;

    /** Unit label (e.g., "PASSAGES", "POSTES") */
    private String quantityUnit;

    /** Unit price HT */
    private BigDecimal unitPrice;
}
