package es.safareyes.parkcontrol.servicios;

import es.safareyes.parkcontrol.client.mock.CineTownClient;
import es.safareyes.parkcontrol.dtos.ResultadoIntegracion;
import es.safareyes.parkcontrol.dtos.integracion.CanjeParkingRequest;
import es.safareyes.parkcontrol.dtos.integracion.CanjeParkingResponse;
import es.safareyes.parkcontrol.exceptions.IntegracionNoDisponibleException;
import es.safareyes.parkcontrol.exceptions.IntegracionRechazadaException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CanjeCineService {

    private static final String SERVICIO = "CINETOWN";
    private final CineTownClient cineTownClient;

    public ResultadoIntegracion validarEntrada(String codigoCine, String matricula) {

        if (codigoCine == null || codigoCine.isBlank()) {
            return ResultadoIntegracion.noAplica(SERVICIO, "El ticket no trae código de cine");
        }

        try {
            CanjeParkingResponse respuesta = cineTownClient.canjear(
                    codigoCine, new CanjeParkingRequest(matricula));

            if (respuesta.valido()) {
                return ResultadoIntegracion.ok(SERVICIO,
                        "Código de cine válido: descuento de 120 minutos aplicado", true);
            } else {
                return ResultadoIntegracion.ok(SERVICIO,
                        "Código de cine no válido: no se aplica descuento", false);
            }

        } catch (IntegracionRechazadaException e) {
            log.warn("CineTown rechazó la petición: {}", e.getMessage());
            return ResultadoIntegracion.rechazado(SERVICIO,
                    "CineTown rechazó el código: " + e.getMessage());

        } catch (IntegracionNoDisponibleException | FeignException e) {
            log.error("CineTown no disponible: {}", e.getMessage());
            return ResultadoIntegracion.noDisponible(SERVICIO,
                    "CineTown no responde: el cobro continúa sin el descuento");
        }
    }
}