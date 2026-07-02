package cl.patria.attendance_service.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "sesion")
@Data
public class Sesion {
    @Id
    private int id;
    @Column(name = "legislatura_id") private int legislaturaId;
    private int numero;
    private String tipo;
    private String estado;
    @Column(name = "fecha_inicio")  private LocalDateTime fechaInicio;
    @Column(name = "fecha_termino") private LocalDateTime fechaTermino;
}
