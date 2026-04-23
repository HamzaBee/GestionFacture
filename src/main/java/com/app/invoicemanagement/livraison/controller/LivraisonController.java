package com.app.invoicemanagement.livraison.controller;

import com.app.invoicemanagement.livraison.dto.LivraisonResponseDTO;
import com.app.invoicemanagement.livraison.dto.LivraisonSearchCriteria;
import com.app.invoicemanagement.livraison.service.LivraisonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/livraisons")
@RequiredArgsConstructor
@Tag(name = "Livraison API", description = "Endpoints for managing delivery notes (Bons de Livraison)")
public class LivraisonController {

    private final LivraisonService livraisonService;

    @Operation(summary = "Search livraisons", description = "Retrieve a paginated list of livraisons based on search criteria.")
    @GetMapping
    public ResponseEntity<Page<LivraisonResponseDTO>> searchLivraisons(LivraisonSearchCriteria criteria, Pageable pageable) {
        return ResponseEntity.ok(livraisonService.searchLivraisons(criteria, pageable));
    }

    @Operation(summary = "Get livraison by ID", description = "Retrieve a single livraison by its ID.")
    @GetMapping("/{id}")
    public ResponseEntity<LivraisonResponseDTO> getLivraisonById(@PathVariable Long id) {
        return ResponseEntity.ok(livraisonService.getLivraisonById(id));
    }
}
