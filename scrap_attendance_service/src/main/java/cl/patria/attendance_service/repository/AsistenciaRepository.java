package cl.patria.attendance_service.repository;

import cl.patria.attendance_service.model.Asistencia;
import cl.patria.attendance_service.model.AsistenciaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AsistenciaRepository extends JpaRepository<Asistencia, AsistenciaId> {
    List<Asistencia> findByDiputadoId(int diputadoId);
    List<Asistencia> findBySesionId(int sesionId);
}
