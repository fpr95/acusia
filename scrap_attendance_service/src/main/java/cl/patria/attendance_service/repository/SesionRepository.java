package cl.patria.attendance_service.repository;

import cl.patria.attendance_service.model.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SesionRepository extends JpaRepository<Sesion, Integer> {
    List<Sesion> findByLegislaturaId(int legislaturaId);
}
