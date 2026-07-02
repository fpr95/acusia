package cl.patria.notification_service.repository;

import cl.patria.notification_service.model.Notificacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class NotificacionRepositoryTest {

    @Autowired
    private NotificacionRepository repository;

    private Notificacion notificacion1;
    private Notificacion notificacion2;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        notificacion1 = new Notificacion();
        notificacion1.setTipo("ASISTENCIA");
        notificacion1.setDiputadoId(1);
        notificacion1.setNombreDiputado("Juan Perez");
        notificacion1.setDescripcion("Asistencia registrada");
        notificacion1.setFechaEvento(LocalDateTime.of(2026, 6, 24, 10, 0));
        notificacion1.setFechaCreacion(LocalDateTime.now());
        notificacion1.setUrlDetalle("http://example.com/asistencia/1");
        notificacion1.setEventoRefId(100);

        notificacion2 = new Notificacion();
        notificacion2.setTipo("VOTACION");
        notificacion2.setDiputadoId(2);
        notificacion2.setNombreDiputado("Maria Soto");
        notificacion2.setDescripcion("Votacion registrada");
        notificacion2.setFechaEvento(LocalDateTime.of(2026, 6, 24, 14, 0));
        notificacion2.setFechaCreacion(LocalDateTime.now());
        notificacion2.setUrlDetalle("http://example.com/votacion/2");
        notificacion2.setEventoRefId(200);
    }

    @Test
    void findAll_ShouldReturnAllNotifications() {
        repository.save(notificacion1);
        repository.save(notificacion2);

        List<Notificacion> result = repository.findAll();

        assertEquals(2, result.size());
    }

    @Test
    void findAll_ShouldReturnEmptyList_WhenNoNotifications() {
        List<Notificacion> result = repository.findAll();

        assertTrue(result.isEmpty());
    }

    @Test
    void findByDiputadoId_ShouldReturnMatchingNotifications() {
        repository.save(notificacion1);
        repository.save(notificacion2);

        List<Notificacion> result = repository.findByDiputadoId(1);

        assertEquals(1, result.size());
        assertEquals("Juan Perez", result.get(0).getNombreDiputado());
    }

    @Test
    void findByDiputadoId_ShouldReturnEmptyList_WhenNoMatch() {
        repository.save(notificacion1);

        List<Notificacion> result = repository.findByDiputadoId(999);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByDiputadoId_ShouldReturnMultiple_WhenSameDiputado() {
        notificacion2.setDiputadoId(1);
        repository.save(notificacion1);
        repository.save(notificacion2);

        List<Notificacion> result = repository.findByDiputadoId(1);

        assertEquals(2, result.size());
    }

    @Test
    void findByDiputadoIdAndTipo_ShouldReturnMatchingNotifications() {
        repository.save(notificacion1);
        repository.save(notificacion2);

        List<Notificacion> result = repository.findByDiputadoIdAndTipo(1, "ASISTENCIA");

        assertEquals(1, result.size());
        assertEquals("Asistencia registrada", result.get(0).getDescripcion());
    }

    @Test
    void findByDiputadoIdAndTipo_ShouldReturnEmptyList_WhenTipoMismatch() {
        repository.save(notificacion1);

        List<Notificacion> result = repository.findByDiputadoIdAndTipo(1, "VOTACION");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByDiputadoIdAndTipo_ShouldReturnEmptyList_WhenDiputadoMismatch() {
        repository.save(notificacion1);

        List<Notificacion> result = repository.findByDiputadoIdAndTipo(999, "ASISTENCIA");

        assertTrue(result.isEmpty());
    }

    @Test
    void existsByTipoAndDiputadoIdAndEventoRefId_ShouldReturnTrue_WhenExists() {
        repository.save(notificacion1);

        boolean exists = repository.existsByTipoAndDiputadoIdAndEventoRefId("ASISTENCIA", 1, 100);

        assertTrue(exists);
    }

    @Test
    void existsByTipoAndDiputadoIdAndEventoRefId_ShouldReturnFalse_WhenNotExists() {
        repository.save(notificacion1);

        boolean exists = repository.existsByTipoAndDiputadoIdAndEventoRefId("VOTACION", 1, 100);

        assertFalse(exists);
    }

    @Test
    void existsByTipoAndDiputadoIdAndEventoRefId_ShouldReturnFalse_WhenAllDifferent() {
        repository.save(notificacion1);

        boolean exists = repository.existsByTipoAndDiputadoIdAndEventoRefId("VOTACION", 999, 999);

        assertFalse(exists);
    }

    @Test
    void save_ShouldPersistAllFields() {
        Notificacion saved = repository.save(notificacion1);

        assertNotNull(saved.getId());
        assertEquals("ASISTENCIA", saved.getTipo());
        assertEquals(1, saved.getDiputadoId());
        assertEquals("Juan Perez", saved.getNombreDiputado());
        assertEquals("Asistencia registrada", saved.getDescripcion());
        assertNotNull(saved.getFechaCreacion());
        assertEquals("http://example.com/asistencia/1", saved.getUrlDetalle());
        assertEquals(100, saved.getEventoRefId());
    }

    @Test
    void delete_ShouldRemoveNotification() {
        Notificacion saved = repository.save(notificacion1);

        repository.delete(saved);

        Optional<Notificacion> result = repository.findById(saved.getId());
        assertTrue(result.isEmpty());
    }

    @Test
    void save_ShouldEnforceUniqueConstraint() {
        repository.save(notificacion1);

        Notificacion duplicate = new Notificacion();
        duplicate.setTipo("ASISTENCIA");
        duplicate.setDiputadoId(1);
        duplicate.setNombreDiputado("Otro");
        duplicate.setFechaCreacion(LocalDateTime.now());
        duplicate.setEventoRefId(100);

        assertThrows(Exception.class, () -> repository.save(duplicate));
    }
}
