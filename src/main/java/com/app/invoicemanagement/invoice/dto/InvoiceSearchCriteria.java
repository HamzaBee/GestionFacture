package com.app.invoicemanagement.invoice.dto;

import com.app.invoicemanagement.invoice.model.enums.InvoiceCategory;
import com.app.invoicemanagement.invoice.model.enums.PaymentStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class InvoiceSearchCriteria {
    private Long id;
    private String raisonSociale;
    private LocalDate startDate;
    private LocalDate endDate;
    private InvoiceCategory category;
    private PaymentStatus paymentStatus;
}
