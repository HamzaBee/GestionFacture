package com.app.invoicemanagement.proposal.controller;

import com.app.invoicemanagement.proposal.dto.ProposalRequest;
import com.app.invoicemanagement.proposal.service.PdfGeneratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/proposals")
@RequiredArgsConstructor
@Tag(name = "Proposal API", description = "Generate professional PDF proposals")
public class ProposalController {

    private final PdfGeneratorService pdfGeneratorService;

    @Operation(summary = "Generate Proposal PDF",
               description = "Takes proposal data and returns a formatted PDF document matching the HOME SHIELD template.")
    @PostMapping("/generate-pdf")
    public ResponseEntity<byte[]> generatePdf(@RequestBody ProposalRequest request) {

        byte[] pdfBytes = pdfGeneratorService.generateProposal(request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.inline()
                        .filename("proposition-" + safe(request.getProposalNumber()) + ".pdf")
                        .build()
        );
        headers.setContentLength(pdfBytes.length);

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    private String safe(String val) {
        return (val != null && !val.isBlank()) ? val.replaceAll("[^a-zA-Z0-9-]", "_") : "draft";
    }
}
