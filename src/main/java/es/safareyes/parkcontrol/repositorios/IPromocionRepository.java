package es.safareyes.parkcontrol.repositorios;

import es.safareyes.parkcontrol.modelos.Promocion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IPromocionRepository extends JpaRepository<Promocion, Integer> {

    // GET 13
    @Query("select p from Promocion p")
    List<Promocion> catalogoPromociones();

    @Query("SELECT COUNT(p) > 0 FROM Promocion p JOIN p.tickets t WHERE t.id = :idTicket AND p.id = :idPromocion")
    boolean existePromocionEnTicket(@Param("idTicket") Integer idTicket, @Param("idPromocion") Integer idPromocion);

    @Query("SELECT p FROM Promocion p JOIN p.tickets t WHERE t.id = :idTicket")
    List<Promocion> findPromocionesByTicket(@Param("idTicket") Integer idTicket);

    Optional<Promocion> findByNombre(String nombre);
}
