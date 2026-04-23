package com.app.invoicemanagement.proposal.controller;

import com.app.invoicemanagement.proposal.dto.ProposalRequest;
import com.app.invoicemanagement.proposal.dto.AttestationRequest;
import com.app.invoicemanagement.proposal.dto.ClientAttestationRequest;
import com.app.invoicemanagement.proposal.dto.LivraisonPdfRequest;
import com.app.invoicemanagement.proposal.service.PdfGeneratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/proposals")
@RequiredArgsConstructor
@Tag(name = "Proposal API", description = "Generate professional PDF documents")
public class ProposalController {

    private final PdfGeneratorService pdfGeneratorService;

    @Operation(summary = "Generate Proposal PDF",
               description = "Takes proposal data and returns a formatted PDF document matching the HOME SHIELD template.")
    @PostMapping("/generate-pdf")
    public ResponseEntity<byte[]> generatePdf(@RequestBody ProposalRequest request) {
        byte[] pdfBytes = pdfGeneratorService.generateProposal(request);
        return createPdfResponse(pdfBytes, "proposition-" + safe(request.getProposalNumber()) + ".pdf");
    }

    @Operation(summary = "Generate Invoice Attestation PDF")
    @PostMapping("/generate-attestation")
    public ResponseEntity<byte[]> generateAttestation(@RequestBody AttestationRequest request) {
        byte[] pdfBytes = pdfGeneratorService.generateInvoiceAttestation(request);
        return createPdfResponse(pdfBytes, "attestation-" + safe(request.getInvoiceNumber()) + ".pdf");
    }

    @Operation(summary = "Generate Client Attestation PDF")
    @PostMapping("/generate-client-attestation")
    public ResponseEntity<byte[]> generateClientAttestation(@RequestBody ClientAttestationRequest request) {
        byte[] pdfBytes = pdfGeneratorService.generateClientAttestation(request);
        return createPdfResponse(pdfBytes, "attestation-client-" + safe(request.getRaisonSociale()) + ".pdf");
    }

    @Operation(summary = "Generate Bon de Livraison PDF")
    @PostMapping("/generate-bon-livraison")
    public ResponseEntity<byte[]> generateBonLivraison(@RequestBody LivraisonPdfRequest request) {
        byte[] pdfBytes = pdfGeneratorService.generateBonLivraison(request);
        return createPdfResponse(pdfBytes, "bon-livraison-" + safe(request.getBonLivraisonNumber()) + ".pdf");
    }

    private ResponseEntity<byte[]> createPdfResponse(byte[] pdfBytes, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.inline()
                        .filename(filename)
                        .build()
        );
        headers.setContentLength(pdfBytes.length);
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    private String safe(String val) {
        return (val != null && !val.isBlank()) ? val.replaceAll("[^a-zA-Z0-9-]", "_") : "document";
    }
}
