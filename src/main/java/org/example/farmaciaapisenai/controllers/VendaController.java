package org.example.farmaciaapisenai.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.example.farmaciaapisenai.dto.VendaRequest;
import org.example.farmaciaapisenai.model.Venda;
import org.example.farmaciaapisenai.service.VendaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    private final VendaService service;

    public VendaController(VendaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Venda>> getAll() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venda> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<Venda>> getByCliente(@PathVariable Integer clienteId) {
        return ResponseEntity.ok(service.buscarPorCliente(clienteId));
    }

    @PostMapping
    public ResponseEntity<Venda> registrarVenda(@Valid @RequestBody VendaRequest request) {
        Venda vendaRealizada = service.realizarVenda(request);
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(vendaRealizada.getId())
            .toUri();
        return ResponseEntity.created(location).body(vendaRealizada);
    }
}
