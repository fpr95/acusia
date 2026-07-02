package cl.patria.attendance_service.controller;

import cl.patria.attendance_service.service.AttendanceService;
import cl.patria.common.sesion.AsistenciaResponse;
import cl.patria.common.sesion.SesionResponse;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AttendanceControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AttendanceService attendanceService;

    @BeforeEach
    void setUp() {
        AttendanceController controller = new AttendanceController();
        ReflectionTestUtils.setField(controller, "attendanceService", attendanceService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private SesionResponse sesion(int id, int legislaturaId) {
        SesionResponse r = new SesionResponse();
        r.setId(id);
        r.setLegislaturaId(legislaturaId);
        r.setNumero(1);
        r.setTipo("Ordinaria");
        r.setEstado("Realizada");
        r.setFechaInicio(LocalDateTime.of(2025, 1, 10, 9, 0));
        r.setFechaTermino(LocalDateTime.of(2025, 1, 10, 13, 0));
        return r;
    }

    private AsistenciaResponse asistencia(int diputadoId, int sesionId, String tipo) {
        AsistenciaResponse r = new AsistenciaResponse();
        r.setDiputadoId(diputadoId);
        r.setSesionId(sesionId);
        r.setTipoAsistencia(tipo);
        r.setNombreDiputado("Nombre");
        r.setAPaternoDiputado("Apellido");
        return r;
    }

    // ── GET /sync/legislatura/{legislaturaId} ──────────────────────────────────

    @Test
    void syncSesiones_shouldReturnList() throws Exception {
        given(attendanceService.syncSesiones(58))
                .willReturn(List.of(sesion(4794, 58), sesion(4795, 58)));

        mockMvc.perform(get("/api/v1/attendance/sync/legislatura/58"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(4794))
                .andExpect(jsonPath("$[0].legislaturaId").value(58))
                .andExpect(jsonPath("$[1].id").value(4795))
                .andExpect(jsonPath("$[1].legislaturaId").value(58));
    }

    @Test
    void syncSesiones_shouldReturnEmptyList() throws Exception {
        given(attendanceService.syncSesiones(58)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/attendance/sync/legislatura/58"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── GET /sync/sesion/{sesionId} ────────────────────────────────────────────

    @Test
    void syncAsistencia_shouldReturnList() throws Exception {
        given(attendanceService.syncAsistencia(4794))
                .willReturn(List.of(asistencia(10, 4794, "Presente"), asistencia(20, 4794, "Ausente")));

        mockMvc.perform(get("/api/v1/attendance/sync/sesion/4794"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].diputadoId").value(10))
                .andExpect(jsonPath("$[0].tipoAsistencia").value("Presente"))
                .andExpect(jsonPath("$[0].sesionId").value(4794))
                .andExpect(jsonPath("$[1].diputadoId").value(20))
                .andExpect(jsonPath("$[1].tipoAsistencia").value("Ausente"))
                .andExpect(jsonPath("$[1].sesionId").value(4794));
    }

    @Test
    void syncAsistencia_shouldReturnEmptyList() throws Exception {
        given(attendanceService.syncAsistencia(999)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/attendance/sync/sesion/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── GET /diputado/{diputadoId} ─────────────────────────────────────────────

    @Test
    void getByDiputado_shouldReturnList() throws Exception {
        given(attendanceService.findByDiputado(10))
                .willReturn(List.of(asistencia(10, 4794, "Presente")));

        mockMvc.perform(get("/api/v1/attendance/diputado/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].diputadoId").value(10))
                .andExpect(jsonPath("$[0].sesionId").value(4794))
                .andExpect(jsonPath("$[0].tipoAsistencia").value("Presente"));
    }

    @Test
    void getByDiputado_shouldReturnEmptyList() throws Exception {
        given(attendanceService.findByDiputado(999)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/attendance/diputado/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── GET /sesion/{sesionId} ─────────────────────────────────────────────────

    @Test
    void getBySesion_shouldReturnList() throws Exception {
        given(attendanceService.findBySesion(4794))
                .willReturn(List.of(asistencia(10, 4794, "Presente")));

        mockMvc.perform(get("/api/v1/attendance/sesion/4794"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].diputadoId").value(10))
                .andExpect(jsonPath("$[0].sesionId").value(4794))
                .andExpect(jsonPath("$[0].tipoAsistencia").value("Presente"));
    }

    @Test
    void getBySesion_shouldReturnEmptyList() throws Exception {
        given(attendanceService.findBySesion(999)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/attendance/sesion/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
