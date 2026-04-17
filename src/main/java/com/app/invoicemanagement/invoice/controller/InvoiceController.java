package com.app.invoicemanagement.invoice.controller;

import com.app.invoicemanagement.invoice.dto.InvoiceSearchCriteria;
import com.app.invoicemanagement.invoice.dto.InvoiceRequestDTO;
import com.app.invoicemanagement.invoice.dto.InvoiceResponseDTO;
import com.app.invoicemanagement.invoice.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoice Management API", description = "Endpoints for managing and searching invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @Operation(summary = "Search invoices", description = "Retrieve a paginated list of invoices based on search criteria.")
    @GetMapping
    public ResponseEntity<Page<InvoiceResponseDTO>> searchInvoices(InvoiceSearchCriteria criteria, Pageable pageable) {
        return ResponseEntity.ok(invoiceService.searchInvoices(criteria, pageable));
    }

    @Operation(summary = "Create an invoice", description = "Create a new invoice. ID is auto-generated.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Invoice successfully created"),
            @ApiResponse(responseCode = "400", description = "Validation failed on the input data")
    })
    @PostMapping
    public ResponseEntity<InvoiceResponseDTO> createInvoice(@Valid @RequestBody InvoiceRequestDTO requestDTO) {
        return new ResponseEntity<>(invoiceService.createInvoice(requestDTO), HttpStatus.CREATED);
    }

    @Operation(summary = "Delete an invoice", description = "Delete an invoice by its ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }
}
