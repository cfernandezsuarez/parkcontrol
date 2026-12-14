package es.safareyes.parkcontrol.controladores;

import es.safareyes.parkcontrol.dtos.integracion.BonificacionResponse;
import es.safareyes.parkcontrol.dtos.integracion.CrearBonificacionRequest;
import es.safareyes.parkcontrol.servicios.BonificacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/integracion")
@RequiredArgsConstructor
public class IntegracionController {

    private final BonificacionService bonificacionService;

    @PostMapping("/bonificaciones")
    public BonificacionResponse aplicar(
            @Valid @RequestBody CrearBonificacionRequest peticion) {
        return bonificacionService.aplicar(peticion);
    }
}
