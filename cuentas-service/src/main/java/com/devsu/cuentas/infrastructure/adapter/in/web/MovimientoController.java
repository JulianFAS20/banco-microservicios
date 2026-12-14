package com.devsu.cuentas.infrastructure.adapter.in.web;

import com.devsu.cuentas.domain.model.Movimiento;
import com.devsu.cuentas.domain.port.in.MovimientoUseCase;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.MovimientoRequest;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.MovimientoResponse;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.MovimientoUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final MovimientoUseCase movimientoUseCase;

    public MovimientoController(MovimientoUseCase movimientoUseCase) {
        this.movimientoUseCase = movimientoUseCase;
    }

    @PostMapping
    public ResponseEntity<MovimientoResponse> registrar(@Valid @RequestBody MovimientoRequest request) {
        Movimiento movimiento = movimientoUseCase.registrar(request.numeroCuenta(), request.valor());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(movimiento.getId()).toUri();
        return ResponseEntity.created(location).body(WebMapper.toResponse(movimiento));
    }

    @GetMapping
    public List<MovimientoResponse> listar(@RequestParam(required = false) String numeroCuenta) {
        return movimientoUseCase.listar(numeroCuenta).stream().map(WebMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public MovimientoResponse obtener(@PathVariable Long id) {
        return WebMapper.toResponse(movimientoUseCase.obtener(id));
    }

    @PutMapping("/{id}")
    public MovimientoResponse actualizar(@PathVariable Long id, @Valid @RequestBody MovimientoUpdateRequest request) {
        return WebMapper.toResponse(movimientoUseCase.actualizar(id, request.valor()));
    }
}
