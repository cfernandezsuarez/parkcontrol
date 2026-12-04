package es.safareyes.parkcontrol.dtos.request;

import es.safareyes.parkcontrol.modelos.EstadoTicket;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ActualizarTicketDTO(
        Integer minutosTotales,
        EstadoTicket estado,
        BigDecimal importe,
        Integer descuento,
        BigDecimal importeDescuento,
        String matricula,
        LocalDateTime horaEntrada,
        LocalDateTime horaSalida
) {}
