package es.safareyes.parkcontrol.dtos.integracion;

import java.time.LocalDateTime;

public record CanjeParkingResponse(
        String codigo,
        boolean valido,
        LocalDateTime fechaSession,
        LocalDateTime canjeadoEn
) {}