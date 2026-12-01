package es.safareyes.parkcontrol.conversores;

import es.safareyes.parkcontrol.dtos.request.ActualizarPlazaDTO;
import es.safareyes.parkcontrol.dtos.request.CrearNuevaPlazaDTO;
import es.safareyes.parkcontrol.modelos.Plaza;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PlazaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "numero", ignore = true)
    @Mapping(target = "estado", ignore = true)
    Plaza toEntity(CrearNuevaPlazaDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "numero", ignore = true)
    void actualizar(@MappingTarget Plaza plaza, ActualizarPlazaDTO dto);

}
