package es.safareyes.parkcontrol.modelos;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(schema = "parkcontrol", name = "promocion")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class Promocion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "min_descuento")
    private Integer minDescuento;

    @Column(name = "tipo")
    @Enumerated(EnumType.ORDINAL)
    private TipoPromocion tipo;

    @ManyToMany(mappedBy = "promociones")
    private List<Ticket> tickets;
}
