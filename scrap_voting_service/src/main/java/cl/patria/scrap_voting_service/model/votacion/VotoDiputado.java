package cl.patria.scrap_voting_service.model.votacion;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "voto_diputado")
@IdClass(VotoDiputadoId.class)
@Data
public class VotoDiputado {
    @Id
    @Column(name = "diputado_id")
    private int diputadoId;

    @Id
    @Column(name = "votacion_id")
    private int votacionId;

    @Column(name = "opcion_voto")
    private String opcionVoto;
}
