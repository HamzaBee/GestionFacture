package com.app.invoicemanagement.client.repository;

import com.app.invoicemanagement.client.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    
    @Query("SELECT COUNT(c) FROM Client c WHERE c.email IS NOT NULL AND c.email != ''")
    long countWithEmail();

    @Query("SELECT c.raisonSociale FROM Client c ORDER BY c.id DESC LIMIT 1")
    String findNewestClientName();
}
