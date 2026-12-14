package com.devsu.clientes.infrastructure.adapter.in.web.dto;

import com.devsu.clientes.domain.model.Genero;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cuerpo del PATCH: todos los campos son opcionales. */
public record ClientePatchRequest(
        @Size(min = 1, max = 100) String nombre,
        Genero genero,
        @Min(0) @Max(150) Integer edad,
        @Size(min = 1, max = 20) String identificacion,
        @Size(min = 1, max = 200) String direccion,
        @Pattern(regexp = "^[0-9+\\- ]{7,20}$", message = "telefono invalido") String telefono,
        @Size(min = 4, max = 72) String contrasena,
        Boolean estado) {
}
