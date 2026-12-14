package com.devsu.clientes.infrastructure.adapter.in.web.dto;

import com.devsu.clientes.domain.model.Genero;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cuerpo del PUT: reemplaza todos los datos; la contrasena es opcional. */
public record ClienteUpdateRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotNull Genero genero,
        @NotNull @Min(0) @Max(150) Integer edad,
        @NotBlank @Size(max = 20) String identificacion,
        @NotBlank @Size(max = 200) String direccion,
        @NotBlank @Pattern(regexp = "^[0-9+\\- ]{7,20}$", message = "telefono invalido") String telefono,
        @Size(min = 4, max = 72) String contrasena,
        @NotNull Boolean estado) {
}
