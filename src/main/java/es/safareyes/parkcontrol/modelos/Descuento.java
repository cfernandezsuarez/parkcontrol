package es.safareyes.parkcontrol.modelos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(schema = "parkcontrol", name = "descuento")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Descuento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ticket", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_promocion", nullable = false)
    private Promocion promocion;

    @Column(name = "minutos", nullable = false)
    private Integer minutos;

    @Column(name = "referencia_externa")
    private String referenciaExterna;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;
}