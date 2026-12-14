package com.devsu.cuentas.infrastructure.adapter.in.web;

import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.port.in.CrearCuentaCommand;
import com.devsu.cuentas.domain.port.in.CuentaUseCase;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.CuentaPatchRequest;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.CuentaRequest;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.CuentaResponse;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.CuentaUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

    private final CuentaUseCase cuentaUseCase;

    public CuentaController(CuentaUseCase cuentaUseCase) {
        this.cuentaUseCase = cuentaUseCase;
    }

    @PostMapping
    public ResponseEntity<CuentaResponse> crear(@Valid @RequestBody CuentaRequest request) {
        Cuenta cuenta = cuentaUseCase.crear(new CrearCuentaCommand(request.numeroCuenta(), request.tipoCuenta(),
                request.saldoInicial(), request.estado(), request.clienteId()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{numeroCuenta}").buildAndExpand(cuenta.getNumeroCuenta()).toUri();
        return ResponseEntity.created(location).body(WebMapper.toResponse(cuenta));
    }

    @GetMapping
    public List<CuentaResponse> listar(@RequestParam(required = false) String clienteId) {
        return cuentaUseCase.listar(clienteId).stream().map(WebMapper::toResponse).toList();
    }

    @GetMapping("/{numeroCuenta}")
    public CuentaResponse obtener(@PathVariable String numeroCuenta) {
        return WebMapper.toResponse(cuentaUseCase.obtener(numeroCuenta));
    }

    @PutMapping("/{numeroCuenta}")
    public CuentaResponse actualizar(@PathVariable String numeroCuenta,
                                     @Valid @RequestBody CuentaUpdateRequest request) {
        return WebMapper.toResponse(cuentaUseCase.actualizar(numeroCuenta, request.tipoCuenta(), request.estado()));
    }

    @PatchMapping("/{numeroCuenta}")
    public CuentaResponse actualizarParcialmente(@PathVariable String numeroCuenta,
                                                 @Valid @RequestBody CuentaPatchRequest request) {
        return WebMapper.toResponse(
                cuentaUseCase.actualizarParcialmente(numeroCuenta, request.tipoCuenta(), request.estado()));
    }
}
