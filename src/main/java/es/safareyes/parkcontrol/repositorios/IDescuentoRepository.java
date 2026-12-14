package es.safareyes.parkcontrol.repositorios;

import es.safareyes.parkcontrol.modelos.Descuento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IDescuentoRepository extends JpaRepository<Descuento, Integer> {

    boolean existsByTicketIdAndPromocionId(Integer ticketId, Integer promocionId);

    @Query("SELECT COUNT(d) > 0 FROM Descuento d WHERE d.ticket.id = :idTicket AND d.promocion.id = :idPromocion")
    boolean existeDescuento(@Param("idTicket") Integer idTicket, @Param("idPromocion") Integer idPromocion);
}
