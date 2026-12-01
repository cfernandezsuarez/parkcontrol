package es.safareyes.parkcontrol.controladores;

import es.safareyes.parkcontrol.dtos.request.ActualizarPlazaDTO;
import es.safareyes.parkcontrol.dtos.request.CrearNuevaPlazaDTO;
import es.safareyes.parkcontrol.dtos.PlazasOcupacionDTO;
import es.safareyes.parkcontrol.exceptions.ReglaNegocio;
import es.safareyes.parkcontrol.modelos.EstadoPlaza;
import es.safareyes.parkcontrol.modelos.Plaza;
import es.safareyes.parkcontrol.modelos.TipoPlaza;
import es.safareyes.parkcontrol.servicios.PlazaService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plazas")
@AllArgsConstructor
public class PlazaController {

    private PlazaService service;

    // GET 1
    @GetMapping
    public Page<Plaza> consultarPlazas(
            @RequestParam(name = "planta") Integer planta,
            @RequestParam(name = "tipo") TipoPlaza tipo,
            @RequestParam(name = "estado") EstadoPlaza estado
            ){
        return service.consultarPlazas(planta, tipo, estado);
    }

    // POST 3
    @PostMapping
    public void crearNuevaPlaza(@Valid @RequestBody CrearNuevaPlazaDTO dto) {
        service.crearNuevaPlaza(dto);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<String> actualizarPlaza(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarPlazaDTO dto) {
        return ResponseEntity.ok(service.actualizarPlaza(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarPlaza(@PathVariable Integer id) {
        return ResponseEntity.ok(service.eliminarPlaza(id));
    }

    // PATCH 4
    @PatchMapping("/{id}/estado")
    public String bloquearPlaza(@PathVariable(name = "id") Integer id) {
        service.bloquearPlaza(id);
        Plaza plaza = service.consultarPlazaPorId(id);

        // Regla si la plaza está ocupada no se puede bloquear
        if (plaza.getEstado() == EstadoPlaza.OCUPADA) {
            throw new ReglaNegocio("No se puede bloquear una plaza ocupada");
        }

        return plaza.getEstado() == EstadoPlaza.BLOQUEADA ? "La plaza ha sido bloqueada correctamente" : "La plaza ha sido desbloqueada correctamente";
    }

    @GetMapping("/total")
    public Long consultarPlazasTotales() {
        return service.consultarPlazasTotales();
    }

    @GetMapping("/total/bloqueada")
    public Long consultarPlazasBloqueadas() {
        return service.consultarPlazasEnMantenimiento();
    }

    @GetMapping("/total/planta")
    public Long consultarPlazasPorPlantaMaxima(@RequestParam Integer planta) {
        return service.consultarPlazasPorPlantaMaxima(planta);
    }

    @GetMapping("/ocupacion")
    public PlazasOcupacionDTO consultarPlazasOcupacion() {
        return service.consultarPlazasOcupacion();
    }

    // GET 2
    @GetMapping("/disponibilidad")
    public List<Plaza> consultarPlazasDisponibles(
            @RequestParam Integer planta,
            @RequestParam TipoPlaza tipo
            ){
        return service.consultarPlazasDisponibles(planta, tipo);
    }

    @GetMapping("/planta/{planta}")
    public List<Plaza> consultarPlazasPorPlanta(@PathVariable Integer planta) {
        return service.consultarPlazasPorPlanta(planta);
    }

    @GetMapping("/admin")
    public ResponseEntity<Page<Plaza>> consultarPlazasTipoPlaza(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.consultarPlazasTipoPlaza(page, size));
    }

}
