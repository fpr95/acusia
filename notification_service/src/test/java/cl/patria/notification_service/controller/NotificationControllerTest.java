package cl.patria.notification_service.controller;

import cl.patria.common.diputado.DiputadoResponse;
import cl.patria.common.notificacion.NotificacionResponse;
import cl.patria.notification_service.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    private MockMvc mockMvc;

    @Mock
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        NotificationController controller = new NotificationController();
        ReflectionTestUtils.setField(controller, "notificationService", notificationService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    // ── Test data factories ────────────────────────────────────────────────────

    private NotificacionResponse notificacion(Long id, String tipo, int diputadoId, String nombre) {
        NotificacionResponse r = new NotificacionResponse();
        r.setId(id);
        r.setTipo(tipo);
        r.setDiputadoId(diputadoId);
        r.setNombreDiputado(nombre);
        r.setDescripcion("Desc " + id);
        r.setFechaCreacion(LocalDateTime.now());
        return r;
    }

    private DiputadoResponse diputado(int id, String nombre) {
        DiputadoResponse d = new DiputadoResponse();
        d.setDiputadoId(id);
        d.setNombreCompleto(nombre);
        return d;
    }

    // ── Notification query endpoints ───────────────────────────────────────────

    @Test
    void getAll_shouldReturnList() throws Exception {
        given(notificationService.findAll())
                .willReturn(List.of(notificacion(1L, "ASISTENCIA", 1, "Juan")));

        mockMvc.perform(get("/api/v1/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void getAll_shouldReturnEmptyList() throws Exception {
        given(notificationService.findAll()).willReturn(List.of());

        mockMvc.perform(get("/api/v1/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getByDiputado_shouldReturnList() throws Exception {
        given(notificationService.findByDiputado(1))
                .willReturn(List.of(notificacion(1L, "VOTACION", 1, "Juan")));

        mockMvc.perform(get("/api/v1/notifications/diputado/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void getByDiputado_shouldReturnEmptyList() throws Exception {
        given(notificationService.findByDiputado(999)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/notifications/diputado/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getByDiputadoAndTipo_shouldReturnList() throws Exception {
        given(notificationService.findByDiputadoAndTipo(1, "VOTACION"))
                .willReturn(List.of(notificacion(1L, "VOTACION", 1, "Juan")));

        mockMvc.perform(get("/api/v1/notifications/diputado/1/tipo/VOTACION"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void getByDiputadoAndTipo_shouldReturnEmptyList() throws Exception {
        given(notificationService.findByDiputadoAndTipo(999, "VOTACION")).willReturn(List.of());

        mockMvc.perform(get("/api/v1/notifications/diputado/999/tipo/VOTACION"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── Deputy proxy endpoints ─────────────────────────────────────────────────

    @Test
    void syncDiputados_shouldReturnList() throws Exception {
        given(notificationService.syncDiputados())
                .willReturn(List.of(diputado(1, "Juan")));

        mockMvc.perform(get("/api/v1/notifications/diputados/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void syncDiputados_shouldReturnEmptyList() throws Exception {
        given(notificationService.syncDiputados()).willReturn(List.of());

        mockMvc.perform(get("/api/v1/notifications/diputados/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getDiputados_shouldReturnList() throws Exception {
        given(notificationService.getDiputados())
                .willReturn(List.of(diputado(1, "Juan"), diputado(2, "Ana")));

        mockMvc.perform(get("/api/v1/notifications/diputados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getDiputados_shouldReturnEmptyList() throws Exception {
        given(notificationService.getDiputados()).willReturn(List.of());

        mockMvc.perform(get("/api/v1/notifications/diputados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getDiputadoById_shouldReturnDiputado() throws Exception {
        given(notificationService.getDiputadoById(1))
                .willReturn(diputado(1, "Juan Perez"));

        mockMvc.perform(get("/api/v1/notifications/diputados/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getDiputadoById_shouldReturnNull_whenNotFound() throws Exception {
        given(notificationService.getDiputadoById(999)).willReturn(null);

        mockMvc.perform(get("/api/v1/notifications/diputados/999"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void getByDistrito_shouldReturnList() throws Exception {
        given(notificationService.getDiputadosByDistrito(10))
                .willReturn(List.of(diputado(1, "Juan")));

        mockMvc.perform(get("/api/v1/notifications/diputados/distrito/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void getByDistrito_shouldReturnEmptyList() throws Exception {
        given(notificationService.getDiputadosByDistrito(999)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/notifications/diputados/distrito/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getByPartido_shouldReturnList() throws Exception {
        given(notificationService.getDiputadosByPartido("PDC"))
                .willReturn(List.of(diputado(1, "Juan")));

        mockMvc.perform(get("/api/v1/notifications/diputados/partido/PDC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void getByPartido_shouldReturnEmptyList() throws Exception {
        given(notificationService.getDiputadosByPartido("XXX")).willReturn(List.of());

        mockMvc.perform(get("/api/v1/notifications/diputados/partido/XXX"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── Generation endpoints ───────────────────────────────────────────────────

    @Test
    void generarAsistencia_shouldReturnList() throws Exception {
        given(notificationService.generarAsistencia(50))
                .willReturn(List.of(notificacion(1L, "ASISTENCIA", 1, "Juan")));

        mockMvc.perform(post("/api/v1/notifications/generar/asistencia/50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void generarAsistencia_shouldReturnEmptyList() throws Exception {
        given(notificationService.generarAsistencia(50)).willReturn(List.of());

        mockMvc.perform(post("/api/v1/notifications/generar/asistencia/50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void generarVotacion_shouldReturnList() throws Exception {
        given(notificationService.generarVotacion(200))
                .willReturn(List.of(notificacion(1L, "VOTACION", 1, "Juan")));

        mockMvc.perform(post("/api/v1/notifications/generar/votacion/200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void generarVotacion_shouldReturnEmptyList() throws Exception {
        given(notificationService.generarVotacion(200)).willReturn(List.of());

        mockMvc.perform(post("/api/v1/notifications/generar/votacion/200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
