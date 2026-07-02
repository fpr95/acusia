package cl.patria.notification_service.repository;

import cl.patria.notification_service.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByDiputadoId(int diputadoId);
    List<Notificacion> findByDiputadoIdAndTipo(int diputadoId, String tipo);
    boolean existsByTipoAndDiputadoIdAndEventoRefId(String tipo, int diputadoId, int eventoRefId);
}
