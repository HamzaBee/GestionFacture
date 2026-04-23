package com.app.invoicemanagement.client.service;

import com.app.invoicemanagement.client.dto.ClientDTO;
import com.app.invoicemanagement.client.mapper.ClientMapper;
import com.app.invoicemanagement.client.model.Client;
import com.app.invoicemanagement.client.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public Page<ClientDTO> getAllClients(Pageable pageable) {
        return clientRepository.findAll(pageable)
                .map(clientMapper::toDTO);
    }

    public List<ClientDTO> getAllClientsList() {
        return clientRepository.findAll().stream()
                .map(clientMapper::toDTO)
                .collect(Collectors.toList());
    }

    public ClientDTO createClient(ClientDTO clientDTO) {
        Client client = clientMapper.toEntity(clientDTO);
        Client savedClient = clientRepository.save(client);
        return clientMapper.toDTO(savedClient);
    }

    public ClientDTO getClientById(Long id) {
        return clientRepository.findById(id)
                .map(clientMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));
    }

    public void deleteClient(Long id) {
        clientRepository.deleteById(id);
    }

    public com.app.invoicemanagement.client.dto.ClientStatsDTO getStats() {
        return com.app.invoicemanagement.client.dto.ClientStatsDTO.builder()
                .totalClients(clientRepository.count())
                .clientsWithEmail(clientRepository.countWithEmail())
                .newestClient(clientRepository.findNewestClientName())
                .newClientsLastMonth(5) // Simulated for now
                .build();
    }
}
