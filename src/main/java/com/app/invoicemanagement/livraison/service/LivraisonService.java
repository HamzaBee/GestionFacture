package com.app.invoicemanagement.livraison.service;

import com.app.invoicemanagement.livraison.dto.LivraisonResponseDTO;
import com.app.invoicemanagement.livraison.dto.LivraisonSearchCriteria;
import com.app.invoicemanagement.livraison.mapper.LivraisonMapper;
import com.app.invoicemanagement.livraison.model.Livraison;
import com.app.invoicemanagement.livraison.repository.LivraisonRepository;
import com.app.invoicemanagement.livraison.repository.LivraisonSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LivraisonService {

    private final LivraisonRepository livraisonRepository;

    public Page<LivraisonResponseDTO> searchLivraisons(LivraisonSearchCriteria criteria, Pageable pageable) {
        Specification<Livraison> spec = LivraisonSpecification.buildSpecification(criteria);
        return livraisonRepository.findAll(spec, pageable).map(LivraisonMapper.INSTANCE::toResponseDTO);
    }

    public LivraisonResponseDTO getLivraisonById(Long id) {
        Livraison livraison = livraisonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livraison not found with id: " + id));
        return LivraisonMapper.INSTANCE.toResponseDTO(livraison);
    }
}
