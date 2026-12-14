package com.devsu.clientes.infrastructure.adapter.in.web;

import com.devsu.clientes.domain.model.Cliente;
import com.devsu.clientes.domain.port.in.ClienteUseCase;
import com.devsu.clientes.infrastructure.adapter.in.web.dto.ClientePatchRequest;
import com.devsu.clientes.infrastructure.adapter.in.web.dto.ClienteRequest;
import com.devsu.clientes.infrastructure.adapter.in.web.dto.ClienteResponse;
import com.devsu.clientes.infrastructure.adapter.in.web.dto.ClienteUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteUseCase clienteUseCase;

    public ClienteController(ClienteUseCase clienteUseCase) {
        this.clienteUseCase = clienteUseCase;
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest request) {
        Cliente creado = clienteUseCase.crear(ClienteWebMapper.toCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{clienteId}").buildAndExpand(creado.getClienteId()).toUri();
        return ResponseEntity.created(location).body(ClienteWebMapper.toResponse(creado));
    }

    @GetMapping
    public List<ClienteResponse> listar() {
        return clienteUseCase.listar().stream().map(ClienteWebMapper::toResponse).toList();
    }

    @GetMapping("/{clienteId}")
    public ClienteResponse obtener(@PathVariable String clienteId) {
        return ClienteWebMapper.toResponse(clienteUseCase.obtener(clienteId));
    }

    @PutMapping("/{clienteId}")
    public ClienteResponse actualizar(@PathVariable String clienteId,
                                      @Valid @RequestBody ClienteUpdateRequest request) {
        return ClienteWebMapper.toResponse(clienteUseCase.actualizar(clienteId, ClienteWebMapper.toCommand(request)));
    }

    @PatchMapping("/{clienteId}")
    public ClienteResponse actualizarParcialmente(@PathVariable String clienteId,
                                                  @Valid @RequestBody ClientePatchRequest request) {
        return ClienteWebMapper.toResponse(
                clienteUseCase.actualizarParcialmente(clienteId, ClienteWebMapper.toCommand(request)));
    }

    @DeleteMapping("/{clienteId}")
    public ResponseEntity<Void> eliminar(@PathVariable String clienteId) {
        clienteUseCase.eliminar(clienteId);
        return ResponseEntity.noContent().build();
    }
}
