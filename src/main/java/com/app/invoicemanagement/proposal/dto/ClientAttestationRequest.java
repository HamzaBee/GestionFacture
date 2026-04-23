package com.app.invoicemanagement.proposal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientAttestationRequest {
    private String raisonSociale;
    private String contactPerson;
    private String address;
    private String email;
    private String todayDate;
}
