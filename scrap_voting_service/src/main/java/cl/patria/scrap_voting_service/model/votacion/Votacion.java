package cl.patria.scrap_voting_service.model.votacion;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "votacion")
@Data
public class Votacion {

    @Id
    private int id;
    private String descripcion;
    private LocalDateTime fecha;

    @Column(name = "total_si")
    private int totalSi;

    @Column(name = "total_no")
    private int totalNo;

    @Column(name = "total_abstencion")
    private int totalAbstencion;

    @Column(name = "total_dispensado")
    private int totalDispensado;

    private String quorum;
    private String resultado;
    private String tipo;
}
