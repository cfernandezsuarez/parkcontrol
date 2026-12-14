package es.safareyes.parkcontrol.servicios;

import es.safareyes.parkcontrol.dtos.integracion.BonificacionResponse;
import es.safareyes.parkcontrol.dtos.integracion.CrearBonificacionRequest;
import es.safareyes.parkcontrol.exceptions.ConflictoException;
import es.safareyes.parkcontrol.exceptions.RecursoNoEncontradoException;
import es.safareyes.parkcontrol.exceptions.ReglaNegocio;
import es.safareyes.parkcontrol.modelos.Descuento;
import es.safareyes.parkcontrol.modelos.EstadoTicket;
import es.safareyes.parkcontrol.modelos.Promocion;
import es.safareyes.parkcontrol.modelos.Ticket;
import es.safareyes.parkcontrol.repositorios.IDescuentoRepository;
import es.safareyes.parkcontrol.repositorios.IPromocionRepository;
import es.safareyes.parkcontrol.repositorios.ITicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class BonificacionService {

    private static final String ORIGEN_FITZONE = "FITZONE";
    private static final String PROMOCION_GIMNASIO = "GIMNASIO";
    private static final int TOPE_MINUTOS = 180;
    private static final int MINUTOS_GIMNASIO = 60;
    private final ITicketRepository ticketRepository;
    private final IPromocionRepository promocionRepository;
    private final IDescuentoRepository descuentoRepository;

    @Transactional
    public BonificacionResponse aplicar(CrearBonificacionRequest peticion) {

        Ticket ticket = ticketRepository.findByMatriculaAndEstado(peticion.matricula(), EstadoTicket.ABIERTO)
                .orElseThrow(() -> new RecursoNoEncontradoException("Recurso no encontrado"));

        if (!ORIGEN_FITZONE.equalsIgnoreCase(peticion.origen())) {
            throw new ReglaNegocio("Origen no reconocido: " + peticion.origen());
        }

        Promocion promocion = promocionRepository.findByNombre("GIMNASIO")
                .orElseThrow(() -> new ReglaNegocio("No existe la promoción " + PROMOCION_GIMNASIO));

        if (descuentoRepository.existeDescuento(ticket.getId(), promocion.getId())) {
            throw new ConflictoException("La promoción " + PROMOCION_GIMNASIO + " ya está aplicada a este ticket");
        }

        int minutosAcumulados = ticketRepository.minutosDescuentoAcumulados(ticket.getId());
        int nuevosMinutos = minutosAcumulados + MINUTOS_GIMNASIO;
        if (nuevosMinutos > TOPE_MINUTOS) {
            throw new ReglaNegocio("No se pueden superar los " + TOPE_MINUTOS +
                    " minutos de descuento por ticket. Actualmente tiene " +
                    minutosAcumulados + " minutos aplicados.");
        }

        Descuento descuento = new Descuento();
        descuento.setTicket(ticket);
        descuento.setPromocion(promocion);
        descuento.setMinutos(MINUTOS_GIMNASIO);
        descuento.setReferenciaExterna(peticion.referencia());
        descuento.setFecha(LocalDateTime.now());
        descuentoRepository.save(descuento);

        if (ticket.getTarifa() == null) {
            throw new ReglaNegocio("El ticket no tiene tarifa asignada");
        }

        BigDecimal importeActual = calcularImporteActual(ticket);

        return new BonificacionResponse(
                ticket.getId(),
                ticket.getMatricula(),
                PROMOCION_GIMNASIO,
                MINUTOS_GIMNASIO,
                importeActual
        );
    }

    private BigDecimal calcularImporteActual(Ticket ticket) {
        LocalDateTime ahora = LocalDateTime.now();
        long minutosTotales = java.time.Duration.between(ticket.getHoraEntrada(), ahora).toMinutes();
        if (java.time.Duration.between(ticket.getHoraEntrada(), ahora).toSecondsPart() > 0) {
            minutosTotales++;
        }

        var tarifa = ticket.getTarifa();
        int minutosDescuento = ticketRepository.minutosDescuentoAcumulados(ticket.getId());
        long minutosCobrados = Math.max(0,
                minutosTotales - tarifa.getMinCortesia() - minutosDescuento);

        if (minutosCobrados == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal importe = BigDecimal.valueOf(minutosCobrados).multiply(tarifa.getPrecio());

        if (tarifa.getTopeMaximo() != null) {
            long dias = (minutosTotales / 1440) + 1;
            BigDecimal topeTotal = BigDecimal.valueOf(tarifa.getTopeMaximo())
                    .multiply(BigDecimal.valueOf(dias));
            if (importe.compareTo(topeTotal) > 0) {
                importe = topeTotal;
            }
        }

        double redondeado = Math.round(importe.doubleValue() * 100.0) / 100.0;
        return BigDecimal.valueOf(redondeado);
    }
}
