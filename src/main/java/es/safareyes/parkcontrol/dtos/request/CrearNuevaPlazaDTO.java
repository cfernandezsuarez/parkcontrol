package es.safareyes.parkcontrol.dtos.request;

import es.safareyes.parkcontrol.modelos.EstadoPlaza;
import es.safareyes.parkcontrol.modelos.TipoPlaza;
import jakarta.validation.constraints.NotNull;

public record CrearNuevaPlazaDTO (

    @NotNull(message = "La planta es obligatoria")
    Integer planta,

    TipoPlaza tipo

){}
