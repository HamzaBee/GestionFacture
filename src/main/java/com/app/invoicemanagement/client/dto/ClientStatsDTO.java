package com.app.invoicemanagement.client.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientStatsDTO {
    private long totalClients;
    private long clientsWithEmail;
    private String newestClient;
    private long newClientsLastMonth;
}
