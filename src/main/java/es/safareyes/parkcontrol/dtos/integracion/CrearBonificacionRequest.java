package es.safareyes.parkcontrol.dtos.integracion;

import jakarta.validation.constraints.NotBlank;

public record CrearBonificacionRequest(
    @NotBlank String matricula,
    @NotBlank String origen,
    @NotBlank String referencia) {}
