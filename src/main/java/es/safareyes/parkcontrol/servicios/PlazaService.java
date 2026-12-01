package es.safareyes.parkcontrol.servicios;

import es.safareyes.parkcontrol.conversores.PlazaMapper;
import es.safareyes.parkcontrol.dtos.request.ActualizarPlazaDTO;
import es.safareyes.parkcontrol.dtos.request.CrearNuevaPlazaDTO;
import es.safareyes.parkcontrol.dtos.PlazasOcupacionDTO;
import es.safareyes.parkcontrol.exceptions.ElementoNoEncontrado;
import es.safareyes.parkcontrol.exceptions.ReglaNegocio;
import es.safareyes.parkcontrol.modelos.EstadoPlaza;
import es.safareyes.parkcontrol.modelos.Plaza;
import es.safareyes.parkcontrol.modelos.TipoPlaza;
import es.safareyes.parkcontrol.repositorios.IPlazaRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Predicate;

@Service
@AllArgsConstructor
public class PlazaService {

    private IPlazaRepository repository;
    private PlazaMapper mapper;

    public Plaza consultarPlazaPorId(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ElementoNoEncontrado("No se encuentra la plaza"));
    }

    public Long consultarPlazasTotales() {
        return repository.count();
    }

    public Page<Plaza> consultarPlazas(Integer planta, TipoPlaza tipoPlaza, EstadoPlaza estadoPlaza) {
        Page<Plaza> plazas = repository.findAllByPlantaAndTipoAndEstado(planta, tipoPlaza, estadoPlaza, PageRequest.of(0, 10));

        if (plazas.isEmpty()) {
            throw new ElementoNoEncontrado("No existen plazas de la planta " + planta + " de tipo " + tipoPlaza + " y estado " + estadoPlaza);
        } else {
            return plazas;
        }
    }

    public PlazasOcupacionDTO consultarPlazasOcupacion() {
        List<Plaza> plazas = repository.findAll();
        return new PlazasOcupacionDTO(
                calcularEstadistica(plazas),
                calcularPorTipo(plazas),
                new PlazasOcupacionDTO.Planta(
                        calcularPlanta(plazas, 0),
                        calcularPlanta(plazas, -1),
                        calcularPlanta(plazas, -2)
                )
        );
    }

    private PlazasOcupacionDTO.Resumen calcularPlanta(List<Plaza> plazas, int numeroPlanta) {
        List<Plaza> plazasPlanta = plazas.stream()
                .filter(plaza -> plaza.getPlanta().equals(numeroPlanta))
                .toList();
        PlazasOcupacionDTO.Estadistica estadistica = calcularEstadistica(plazasPlanta);
        return new PlazasOcupacionDTO.Resumen(
                estadistica.libres(), estadistica.ocupadas(), estadistica.bloqueadas(), estadistica.capacidad(),
                calcularPorTipo(plazasPlanta)
        );
    }

    private PlazasOcupacionDTO.Tipo calcularPorTipo(List<Plaza> plazas) {
        return new PlazasOcupacionDTO.Tipo(
                calcularEstadistica(plazas, plaza -> plaza.getTipo() == TipoPlaza.NORMAL),
                calcularEstadistica(plazas, plaza -> plaza.getTipo() == TipoPlaza.PMR),
                calcularEstadistica(plazas, plaza -> plaza.getTipo() == TipoPlaza.ELECTRICA)
        );
    }

    private PlazasOcupacionDTO.Estadistica calcularEstadistica(List<Plaza> plazas) {
        return calcularEstadistica(plazas, plaza -> true);
    }

    private PlazasOcupacionDTO.Estadistica calcularEstadistica(List<Plaza> plazas, Predicate<Plaza> filtro) {
        List<Plaza> filtradas = plazas.stream().filter(filtro).toList();
        long ocupadas = filtradas.stream().filter(plaza -> plaza.getEstado() == EstadoPlaza.OCUPADA).count();
        long bloqueadas = filtradas.stream().filter(plaza -> plaza.getEstado() == EstadoPlaza.BLOQUEADA).count();
        long capacidad = filtradas.size();
        return new PlazasOcupacionDTO.Estadistica(capacidad - ocupadas - bloqueadas, ocupadas, bloqueadas, capacidad);
    }

    public List<Plaza> consultarPlazasDisponibles(Integer planta, TipoPlaza tipoPlaza) {

        List<Plaza> plazas = repository.plazasLibresPorPlantaTipo(planta, tipoPlaza);

        if (plazas.isEmpty()) {
            throw new ElementoNoEncontrado("No existen plazas disponibles para la planta " + planta + " de tipo " + tipoPlaza);
        } else {
            return plazas;
        }
    }

    public Long consultarPlazasPorPlantaMaxima(Integer planta) {
        return repository.countByPlanta(planta);
    }

    public Long consultarPlazasEnMantenimiento() {
        return repository.countByEstado(EstadoPlaza.BLOQUEADA);
    }

    public void crearNuevaPlaza(CrearNuevaPlazaDTO dto) {
        Plaza plaza = mapper.toEntity(dto);
        plaza.setNumero((int) (repository.findMaxNumero() + 1));
        plaza.setEstado(EstadoPlaza.LIBRE);
        repository.save(plaza);
    }

    public String actualizarPlaza(Integer id, ActualizarPlazaDTO dto) {

        Plaza plaza = repository.findById(id)
                .orElseThrow(() -> new ReglaNegocio("Plaza no encontrada"));

        mapper.actualizar(plaza, dto);
        repository.save(plaza);

        return "Plaza actualizada correctamente";
    }

    public String eliminarPlaza(Integer id) {
        Plaza plaza = repository.findById(id)
                .orElseThrow(() -> new ReglaNegocio("Plaza no encontrada"));

        if (plaza.getEstado() == EstadoPlaza.OCUPADA) {
            throw new ReglaNegocio("No se puede eliminar una plaza ocupada");
        }

        repository.delete(plaza);
        return "Plaza eliminada correctamente";
    }

    public void bloquearPlaza(Integer id) {
        Plaza plaza = repository.findById(id)
                .orElseThrow(() -> new ElementoNoEncontrado("No se encuentra la plaza"));
        EstadoPlaza estadoBloqueado = EstadoPlaza.BLOQUEADA;
        EstadoPlaza estadoLibre = EstadoPlaza.LIBRE;
        EstadoPlaza estadoOcupada = EstadoPlaza.OCUPADA;

        // RN-09
        if (plaza.getEstado().equals(estadoOcupada)) return;

        if (plaza.getEstado().equals(estadoBloqueado)) {
            plaza.setEstado(estadoLibre);
        } else if (plaza.getEstado().equals(estadoLibre)) {
            plaza.setEstado(estadoBloqueado);
        }
        repository.save(plaza);
    }

    public List<Plaza> consultarPlazasPorPlanta(Integer planta) {
        return repository.findByPlantaOrderByNumeroAsc(planta);
    }

    public Page<Plaza> consultarPlazasTipoPlaza(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable);
    }

}
