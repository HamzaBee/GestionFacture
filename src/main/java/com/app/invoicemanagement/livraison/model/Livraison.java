package com.app.invoicemanagement.livraison.model;

import com.app.invoicemanagement.invoice.model.Invoice;
import com.app.invoicemanagement.livraison.model.enums.LivraisonStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "livraisons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livraison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bonLivraisonNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    private String clientName;

    private LocalDate dateEmission;

    private LocalDate dateLivraison;

    @Enumerated(EnumType.STRING)
    private LivraisonStatus status;
}
