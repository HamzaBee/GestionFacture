package com.app.invoicemanagement.livraison.repository;

import com.app.invoicemanagement.livraison.dto.LivraisonSearchCriteria;
import com.app.invoicemanagement.livraison.model.Livraison;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class LivraisonSpecification {

    public static Specification<Livraison> buildSpecification(LivraisonSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.getClientName() != null && !criteria.getClientName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("clientName")),
                        "%" + criteria.getClientName().toLowerCase() + "%"));
            }

            if (criteria.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateEmission"), criteria.getStartDate()));
            }

            if (criteria.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dateEmission"), criteria.getEndDate()));
            }

            if (criteria.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.getStatus()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
