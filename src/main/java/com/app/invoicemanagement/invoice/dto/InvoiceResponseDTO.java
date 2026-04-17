package com.app.invoicemanagement.invoice.dto;

import com.app.invoicemanagement.invoice.model.enums.InvoiceCategory;
import com.app.invoicemanagement.invoice.model.enums.PaymentMethod;
import com.app.invoicemanagement.invoice.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceResponseDTO(
    Long id,
    InvoiceCategory category,
    String raisonSociale,
    String invoiceNumber,
    String deliveryNoteNumber,
    BigDecimal amount,
    LocalDate paymentDate,
    PaymentMethod paymentMethod,
    PaymentStatus paymentStatus,
    String contact
) {}
