package es.safareyes.parkcontrol.repositorios;

import es.safareyes.parkcontrol.dtos.response.OcupacionPlantaResponse;
import es.safareyes.parkcontrol.modelos.EstadoPlaza;
import es.safareyes.parkcontrol.modelos.Plaza;
import es.safareyes.parkcontrol.modelos.TipoPlaza;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface IPlazaRepository extends JpaRepository<Plaza, Integer> {

    // GET 1
    Page<Plaza> findAllByPlantaAndTipoAndEstado(Integer planta, TipoPlaza tipo, EstadoPlaza estado, Pageable pageable);

    // GET 2
    @Query(value = "select p from Plaza p where p.estado = es.safareyes.parkcontrol.modelos.EstadoPlaza.LIBRE and p.planta = :planta and p.tipo = :tipoPlaza")
    List<Plaza> plazasLibresPorPlantaTipo(
            @Param("planta") Integer planta,
            @Param("tipoPlaza") TipoPlaza tipoPlaza);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT p FROM Plaza p WHERE p.estado = :estado AND p.tipo = :tipo ORDER BY p.planta DESC, p.numero ASC")
    List<Plaza> plazasLibresPorTipo(
            @Param("estado") EstadoPlaza estado,
            @Param("tipo") TipoPlaza tipo,
            Pageable pageable
    );

    // GET 16
    @Query("SELECT new es.safareyes.parkcontrol.dtos.response.OcupacionPlantaResponse(" +
            "p.planta, COUNT(p.id), null) " +
            "FROM Plaza p " +
            "WHERE p.estado = 1 " +
            "GROUP BY p.planta " +
            "ORDER BY p.planta")
    List<OcupacionPlantaResponse> ocupacionPorPlanta();

    // GET EXTRA
    Long countPlazaByEstado(EstadoPlaza estado);

    long countByEstado(EstadoPlaza estado);

    long countByPlanta(Integer planta);

    boolean existsByNumero(Integer numero);

    List<Plaza> findByPlantaOrderByNumeroAsc(Integer planta);

    @Query("SELECT COALESCE(MAX(p.numero), 0) FROM Plaza p")
    int findMaxNumero();
}
