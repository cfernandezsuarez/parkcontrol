package es.safareyes.parkcontrol.dtos.integracion;

import java.math.BigDecimal;

public record BonificacionResponse(
        Integer ticketId,
        String matricula,
        String promocion,
        Integer minutosAplicados,
        BigDecimal importeActual
) {}
