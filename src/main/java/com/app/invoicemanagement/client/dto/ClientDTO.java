package com.app.invoicemanagement.client.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientDTO {
    private Long id;
    private String raisonSociale;
    private String address;
    private String phone;
    private String email;
    private String contactPerson;
    private LocalDateTime createdAt;
}
