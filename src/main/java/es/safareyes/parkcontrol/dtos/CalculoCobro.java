package es.safareyes.parkcontrol.dtos;

import java.math.BigDecimal;

public record CalculoCobro(

        long minutosTotales,
        int minutosDescuento,
        boolean esAbonado,
        long minutosCobrados,
        BigDecimal importe

) {}
