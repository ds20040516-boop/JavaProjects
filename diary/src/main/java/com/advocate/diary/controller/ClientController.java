package com.advocate.diary.controller;

import com.advocate.diary.dto.requestdto.ClientRequest;
import com.advocate.diary.dto.responsedto.ClientResponse;
import com.advocate.diary.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/diary/clients")
public class ClientController {
    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<ClientResponse> saveClient(@Valid @RequestBody ClientRequest request) {
        request.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ClientResponse.from(clientService.saveClient(request.toEntity())));
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients().stream().map(ClientResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> getClientById(@PathVariable Long id) {
        return ResponseEntity.ok(ClientResponse.from(clientService.getClientById(id)));
    }

    @GetMapping("/search/keyword")
    public ResponseEntity<List<ClientResponse>> searchClientsByKeyword(@RequestParam String keyword) {
        return ResponseEntity.ok(clientService.searchClients(keyword).stream().map(ClientResponse::from).toList());
    }

    @PutMapping
    public ResponseEntity<ClientResponse> updateClient(@Valid @RequestBody ClientRequest request) {
        return ResponseEntity.ok(ClientResponse.from(clientService.updateClient(request.toEntity())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClientById(id);
        return ResponseEntity.noContent().build();
    }
}