package cl.patria.scrap_voting_service.controller;

import cl.patria.common.votacion.VotacionResponse;
import cl.patria.common.votacion.VotoDiputadoResponse;
import cl.patria.scrap_voting_service.service.VotacionService;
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
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class VotacionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VotacionService votacionService;

    @BeforeEach
    void setUp() {
        VotacionController controller = new VotacionController();
        ReflectionTestUtils.setField(controller, "votacionService", votacionService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private VotacionResponse votacion(int id, String desc, LocalDateTime fecha, String resultado) {
        VotacionResponse r = new VotacionResponse();
        r.setId(id);
        r.setDescripcion(desc);
        r.setFecha(fecha);
        r.setResultado(resultado);
        return r;
    }

    private VotoDiputadoResponse voto(int diputadoId, int votacionId, String opcion) {
        VotoDiputadoResponse r = new VotoDiputadoResponse();
        r.setDiputadoId(diputadoId);
        r.setVotacionId(votacionId);
        r.setOpcionVoto(opcion);
        return r;
    }

    // ── GET /anno/{anno} ────────────────────────────────────────────────────────

    @Test
    void getVotacionesByAnno_shouldReturnList() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2024, 1, 15, 10, 0);
        given(votacionService.getVotacionesByAnno(2024))
                .willReturn(List.of(votacion(89242, "Test", fecha, "Aprobado")));

        mockMvc.perform(get("/api/v1/voting/anno/2024"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(89242))
                .andExpect(jsonPath("$[0].descripcion").value("Test"));
    }

    @Test
    void getVotacionesByAnno_shouldReturnEmptyList() throws Exception {
        given(votacionService.getVotacionesByAnno(2024)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/voting/anno/2024"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── GET /{votacionId} ───────────────────────────────────────────────────────

    @Test
    void getVotacionById_shouldReturnVotacion_whenFound() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2024, 1, 15, 10, 0);
        given(votacionService.getVotacionById(89242))
                .willReturn(Optional.of(votacion(89242, "Test", fecha, "Aprobado")));

        mockMvc.perform(get("/api/v1/voting/89242"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(89242))
                .andExpect(jsonPath("$.descripcion").value("Test"));
    }

    @Test
    void getVotacionById_shouldReturn404_whenNotFound() throws Exception {
        given(votacionService.getVotacionById(999)).willReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/voting/999"))
                .andExpect(status().isNotFound());
    }

    // ── GET /{votacionId}/detalle ───────────────────────────────────────────────

    @Test
    void getDetalle_shouldReturnList() throws Exception {
        given(votacionService.getVotacionDetalle(200))
                .willReturn(List.of(voto(1, 200, "Afirmativo"), voto(2, 200, "En Contra")));

        mockMvc.perform(get("/api/v1/voting/200/detalle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].diputadoId").value(1))
                .andExpect(jsonPath("$[0].opcionVoto").value("Afirmativo"));
    }

    @Test
    void getDetalle_shouldReturnEmptyList() throws Exception {
        given(votacionService.getVotacionDetalle(999)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/voting/999/detalle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── GET /sync/votacion/{votacionId} ─────────────────────────────────────────

    @Test
    void syncVotacion_shouldReturnList() throws Exception {
        given(votacionService.syncVotacion(200))
                .willReturn(List.of(voto(1, 200, "Afirmativo")));

        mockMvc.perform(get("/api/v1/voting/sync/votacion/200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].diputadoId").value(1));
    }

    @Test
    void syncVotacion_shouldReturnEmptyList() throws Exception {
        given(votacionService.syncVotacion(999)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/voting/sync/votacion/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
