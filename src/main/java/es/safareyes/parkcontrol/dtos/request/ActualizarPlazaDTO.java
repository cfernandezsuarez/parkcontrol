package es.safareyes.parkcontrol.dtos.request;

import es.safareyes.parkcontrol.modelos.EstadoPlaza;
import es.safareyes.parkcontrol.modelos.TipoPlaza;
import jakarta.validation.constraints.NotNull;

public record ActualizarPlazaDTO(

        @NotNull(message = "La planta es obligatoria")
        Integer planta,

        TipoPlaza tipo,

        @NotNull(message = "El estado de la plaza es obligatorio")
        EstadoPlaza estado

) {}
