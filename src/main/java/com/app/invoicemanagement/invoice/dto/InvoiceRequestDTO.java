package com.app.invoicemanagement.invoice.dto;

import com.app.invoicemanagement.invoice.model.enums.InvoiceCategory;
import com.app.invoicemanagement.invoice.model.enums.PaymentMethod;
import com.app.invoicemanagement.invoice.model.enums.PaymentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceRequestDTO(
    
    @NotNull(message = "Category is mandatory")
    InvoiceCategory category,
    
    @NotBlank(message = "Raison sociale is mandatory")
    String raisonSociale,
    
    @NotNull(message = "Amount is mandatory")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than zero")
    BigDecimal amount,
    
    LocalDate paymentDate,
    
    @NotNull(message = "Payment method is mandatory")
    PaymentMethod paymentMethod,
    
    @NotNull(message = "Payment status is mandatory")
    PaymentStatus paymentStatus,
    
    String contact
) {}
