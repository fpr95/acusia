package cl.patria.notification_service.service.impl;

import cl.patria.common.diputado.DiputadoResponse;
import cl.patria.common.notificacion.NotificacionResponse;
import cl.patria.common.sesion.AsistenciaResponse;
import cl.patria.common.votacion.VotacionResponse;
import cl.patria.common.votacion.VotoDiputadoResponse;
import cl.patria.notification_service.model.Notificacion;
import cl.patria.notification_service.repository.NotificacionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class INotificationServiceTest {

    private static final String PROFILE_URL = "http://profile:8087";
    private static final String ATTENDANCE_URL = "http://attendance:8085";
    private static final String VOTING_URL = "http://voting:8088";

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @Mock
    private NotificacionRepository repo;

    private INotificationService service;

    @Captor
    private ArgumentCaptor<Notificacion> notificacionCaptor;

    @BeforeEach
    void setUp() {
        service = new INotificationService(webClient);
        ReflectionTestUtils.setField(service, "profileUrl", PROFILE_URL);
        ReflectionTestUtils.setField(service, "attendanceUrl", ATTENDANCE_URL);
        ReflectionTestUtils.setField(service, "votingUrl", VOTING_URL);
        ReflectionTestUtils.setField(service, "repo", repo);
        lenient().doReturn(requestHeadersUriSpec).when(webClient).get();
    }

    // ── WebClient mock helpers ─────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private <T> void mockListCall(String url, List<T> result) {
        WebClient.RequestHeadersSpec<?> spec = mock();
        WebClient.ResponseSpec responseSpec = mock();
        doReturn(spec).when(requestHeadersUriSpec).uri(url);
        doReturn(responseSpec).when(spec).retrieve();
        given(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
                .willReturn(result != null ? Mono.just(result) : Mono.empty());
    }

    @SuppressWarnings("unchecked")
    private <T> void mockObjectCall(String url, T result) {
        WebClient.RequestHeadersSpec<?> spec = mock();
        WebClient.ResponseSpec responseSpec = mock();
        doReturn(spec).when(requestHeadersUriSpec).uri(url);
        doReturn(responseSpec).when(spec).retrieve();
        given(responseSpec.bodyToMono((Class) any()))
                .willReturn(result != null ? Mono.just(result) : Mono.empty());
    }

    // ── Test data factories ────────────────────────────────────────────────────

    private DiputadoResponse diputado(int id, String nombre) {
        DiputadoResponse d = new DiputadoResponse();
        d.setDiputadoId(id);
        d.setNombreCompleto(nombre);
        return d;
    }

    private Notificacion notificacion(Long id, String tipo, int diputadoId, String nombre,
                                      String desc, int eventoRefId) {
        Notificacion n = new Notificacion();
        n.setId(id);
        n.setTipo(tipo);
        n.setDiputadoId(diputadoId);
        n.setNombreDiputado(nombre);
        n.setDescripcion(desc);
        n.setFechaCreacion(LocalDateTime.now());
        n.setEventoRefId(eventoRefId);
        return n;
    }

    // ── Deputy proxy tests ─────────────────────────────────────────────────────

    @Test
    void getDiputados_shouldReturnList() {
        List<DiputadoResponse> expected = List.of(diputado(1, "A"), diputado(2, "B"));
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados", expected);

        List<DiputadoResponse> result = service.getDiputados();

        assertThat(result).hasSize(2);
    }

    @Test
    void getDiputados_shouldReturnNull_whenNull() {
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados", null);

        List<DiputadoResponse> result = service.getDiputados();

        assertThat(result).isNull();
    }

    @Test
    void getDiputadoById_shouldReturnDiputado() {
        DiputadoResponse expected = diputado(1, "Juan Perez");
        mockObjectCall(PROFILE_URL + "/api/v1/profile/diputados/1", expected);

        DiputadoResponse result = service.getDiputadoById(1);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void getDiputadoById_shouldReturnNull_whenNotFound() {
        mockObjectCall(PROFILE_URL + "/api/v1/profile/diputados/999", null);

        DiputadoResponse result = service.getDiputadoById(999);

        assertThat(result).isNull();
    }

    @Test
    void getDiputadosByDistrito_shouldReturnList() {
        List<DiputadoResponse> expected = List.of(diputado(1, "A"), diputado(2, "B"));
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados/distrito/10", expected);

        List<DiputadoResponse> result = service.getDiputadosByDistrito(10);

        assertThat(result).hasSize(2);
    }

    @Test
    void getDiputadosByDistrito_shouldReturnNull_whenNull() {
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados/distrito/10", null);

        List<DiputadoResponse> result = service.getDiputadosByDistrito(10);

        assertThat(result).isNull();
    }

    @Test
    void getDiputadosByPartido_shouldReturnList() {
        List<DiputadoResponse> expected = List.of(diputado(1, "A"));
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados/partido/PDC", expected);

        List<DiputadoResponse> result = service.getDiputadosByPartido("PDC");

        assertThat(result).hasSize(1);
    }

    @Test
    void getDiputadosByPartido_shouldReturnNull_whenNull() {
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados/partido/PDC", null);

        List<DiputadoResponse> result = service.getDiputadosByPartido("PDC");

        assertThat(result).isNull();
    }

    @Test
    void syncDiputados_shouldReturnList() {
        List<DiputadoResponse> expected = List.of(diputado(1, "A"));
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados/sync", expected);

        List<DiputadoResponse> result = service.syncDiputados();

        assertThat(result).hasSize(1);
    }

    // ── Notification query tests ───────────────────────────────────────────────

    @Test
    void findAll_shouldReturnList() {
        Notificacion n1 = notificacion(1L, "ASISTENCIA", 1, "Juan", "Desc1", 100);
        Notificacion n2 = notificacion(2L, "VOTACION", 2, "Ana", "Desc2", 101);
        given(repo.findAll()).willReturn(List.of(n1, n2));

        List<NotificacionResponse> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getTipo()).isEqualTo("ASISTENCIA");
        assertThat(result.get(1).getTipo()).isEqualTo("VOTACION");
    }

    @Test
    void findAll_shouldReturnEmpty_whenNoNotifications() {
        given(repo.findAll()).willReturn(List.of());

        List<NotificacionResponse> result = service.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void findByDiputado_shouldReturnList() {
        Notificacion n1 = notificacion(1L, "ASISTENCIA", 1, "Juan", "Desc", 100);
        given(repo.findByDiputadoId(1)).willReturn(List.of(n1));

        List<NotificacionResponse> result = service.findByDiputado(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDiputadoId()).isEqualTo(1);
    }

    @Test
    void findByDiputado_shouldReturnEmpty_whenNone() {
        given(repo.findByDiputadoId(999)).willReturn(List.of());

        List<NotificacionResponse> result = service.findByDiputado(999);

        assertThat(result).isEmpty();
    }

    @Test
    void findByDiputadoAndTipo_shouldReturnList() {
        Notificacion n1 = notificacion(1L, "VOTACION", 1, "Juan", "Desc", 100);
        given(repo.findByDiputadoIdAndTipo(1, "VOTACION")).willReturn(List.of(n1));

        List<NotificacionResponse> result = service.findByDiputadoAndTipo(1, "VOTACION");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTipo()).isEqualTo("VOTACION");
    }

    @Test
    void findByDiputadoAndTipo_shouldReturnEmpty_whenNone() {
        given(repo.findByDiputadoIdAndTipo(999, "VOTACION")).willReturn(List.of());

        List<NotificacionResponse> result = service.findByDiputadoAndTipo(999, "VOTACION");

        assertThat(result).isEmpty();
    }

    // ── Generation: Asistencia ─────────────────────────────────────────────────

    @Test
    void generarAsistencia_shouldCreateNotifications() {
        AsistenciaResponse a1 = asistencia(1, "PRESENTE");
        AsistenciaResponse a2 = asistencia(2, "AUSENTE");
        mockListCall(ATTENDANCE_URL + "/api/v1/attendance/sync/sesion/50", List.of(a1, a2));
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados",
                List.of(diputado(1, "Juan Perez"), diputado(2, "Ana Lopez")));

        given(repo.existsByTipoAndDiputadoIdAndEventoRefId("ASISTENCIA", 1, 50)).willReturn(false);
        given(repo.existsByTipoAndDiputadoIdAndEventoRefId("ASISTENCIA", 2, 50)).willReturn(false);
        given(repo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<NotificacionResponse> result = service.generarAsistencia(50);

        assertThat(result).hasSize(2);
        verify(repo, times(2)).save(notificacionCaptor.capture());
        assertThat(notificacionCaptor.getAllValues().get(0).getNombreDiputado()).isEqualTo("Juan Perez");
        assertThat(notificacionCaptor.getAllValues().get(1).getNombreDiputado()).isEqualTo("Ana Lopez");
        assertThat(result.get(0).getNombreDiputado()).isEqualTo("Juan Perez");
        assertThat(result.get(1).getDescripcion()).contains("AUSENTE");
    }

    @Test
    void generarAsistencia_shouldSkipDuplicates() {
        AsistenciaResponse a1 = asistencia(1, "PRESENTE");
        AsistenciaResponse a2 = asistencia(2, "AUSENTE");
        mockListCall(ATTENDANCE_URL + "/api/v1/attendance/sync/sesion/50", List.of(a1, a2));
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados",
                List.of(diputado(1, "Juan Perez"), diputado(2, "Ana Lopez")));

        given(repo.existsByTipoAndDiputadoIdAndEventoRefId("ASISTENCIA", 1, 50)).willReturn(true);
        given(repo.existsByTipoAndDiputadoIdAndEventoRefId("ASISTENCIA", 2, 50)).willReturn(false);
        given(repo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<NotificacionResponse> result = service.generarAsistencia(50);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDiputadoId()).isEqualTo(2);
        verify(repo, times(1)).save(any());
    }

    @Test
    void generarAsistencia_shouldReturnEmpty_whenNoAsistencias() {
        mockListCall(ATTENDANCE_URL + "/api/v1/attendance/sync/sesion/50", List.of());

        List<NotificacionResponse> result = service.generarAsistencia(50);

        assertThat(result).isEmpty();
        verifyNoInteractions(repo);
    }

    @Test
    void generarAsistencia_shouldReturnEmpty_whenNullAsistencias() {
        mockListCall(ATTENDANCE_URL + "/api/v1/attendance/sync/sesion/50", null);

        List<NotificacionResponse> result = service.generarAsistencia(50);

        assertThat(result).isEmpty();
        verifyNoInteractions(repo);
    }

    @Test
    void generarAsistencia_shouldFallbackName_whenDiputadoNotInMap() {
        AsistenciaResponse a1 = asistencia(99, "PRESENTE");
        mockListCall(ATTENDANCE_URL + "/api/v1/attendance/sync/sesion/50", List.of(a1));
        mockListCall(PROFILE_URL + "/api/v1/profile/diputados",
                List.of(diputado(1, "Juan Perez")));

        given(repo.existsByTipoAndDiputadoIdAndEventoRefId("ASISTENCIA", 99, 50)).willReturn(false);
        given(repo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<NotificacionResponse> result = service.generarAsistencia(50);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNombreDiputado()).isEqualTo("Diputado #99");
    }

    // ── Generation: Votacion ───────────────────────────────────────────────────

    @Test
    void generarVotacion_shouldCreateNotifications() {
        VotoDiputadoResponse v1 = voto(1, "APRUEBA");
        VotoDiputadoResponse v2 = voto(2, "RECHAZA");
        mockListCall(VOTING_URL + "/api/v1/voting/sync/votacion/200", List.of(v1, v2));

        VotacionResponse votacion = new VotacionResponse();
        votacion.setDescripcion("Ley de presupuesto");
        votacion.setFecha(LocalDateTime.now());
        mockObjectCall(VOTING_URL + "/api/v1/voting/200", votacion);

        mockListCall(PROFILE_URL + "/api/v1/profile/diputados",
                List.of(diputado(1, "Juan Perez"), diputado(2, "Ana Lopez")));

        given(repo.existsByTipoAndDiputadoIdAndEventoRefId("VOTACION", 1, 200)).willReturn(false);
        given(repo.existsByTipoAndDiputadoIdAndEventoRefId("VOTACION", 2, 200)).willReturn(false);
        given(repo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<NotificacionResponse> result = service.generarVotacion(200);

        assertThat(result).hasSize(2);
        verify(repo, times(2)).save(notificacionCaptor.capture());
        assertThat(notificacionCaptor.getAllValues().get(0).getDescripcion())
                .contains("Ley de presupuesto").contains("APRUEBA");
        assertThat(notificacionCaptor.getAllValues().get(1).getDescripcion())
                .contains("Ley de presupuesto").contains("RECHAZA");
        assertThat(result.get(0).getDescripcion()).contains("Ley de presupuesto");
        assertThat(result.get(1).getDescripcion()).contains("RECHAZA");
    }

    @Test
    void generarVotacion_shouldHandleNullDescription() {
        VotoDiputadoResponse v1 = voto(1, "APRUEBA");
        mockListCall(VOTING_URL + "/api/v1/voting/sync/votacion/200", List.of(v1));

        VotacionResponse votacion = new VotacionResponse();
        votacion.setFecha(LocalDateTime.now());
        mockObjectCall(VOTING_URL + "/api/v1/voting/200", votacion);

        mockListCall(PROFILE_URL + "/api/v1/profile/diputados",
                List.of(diputado(1, "Juan Perez")));

        given(repo.existsByTipoAndDiputadoIdAndEventoRefId("VOTACION", 1, 200)).willReturn(false);
        given(repo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<NotificacionResponse> result = service.generarVotacion(200);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDescripcion()).contains("Votación #200");
    }

    @Test
    void generarVotacion_shouldSkipDuplicates() {
        VotoDiputadoResponse v1 = voto(1, "APRUEBA");
        mockListCall(VOTING_URL + "/api/v1/voting/sync/votacion/200", List.of(v1));

        VotacionResponse votacion = new VotacionResponse();
        votacion.setDescripcion("Test");
        mockObjectCall(VOTING_URL + "/api/v1/voting/200", votacion);

        mockListCall(PROFILE_URL + "/api/v1/profile/diputados",
                List.of(diputado(1, "Juan Perez")));

        given(repo.existsByTipoAndDiputadoIdAndEventoRefId("VOTACION", 1, 200)).willReturn(true);

        List<NotificacionResponse> result = service.generarVotacion(200);

        assertThat(result).isEmpty();
        verify(repo, never()).save(any());
    }

    @Test
    void generarVotacion_shouldReturnEmpty_whenNoVotos() {
        mockListCall(VOTING_URL + "/api/v1/voting/sync/votacion/200", List.of());

        List<NotificacionResponse> result = service.generarVotacion(200);

        assertThat(result).isEmpty();
        verifyNoInteractions(repo);
    }

    @Test
    void generarVotacion_shouldReturnEmpty_whenNullVotos() {
        mockListCall(VOTING_URL + "/api/v1/voting/sync/votacion/200", null);

        List<NotificacionResponse> result = service.generarVotacion(200);

        assertThat(result).isEmpty();
        verifyNoInteractions(repo);
    }

    // ── Helpers for inline test data ───────────────────────────────────────────

    private AsistenciaResponse asistencia(int diputadoId, String tipo) {
        AsistenciaResponse a = new AsistenciaResponse();
        a.setDiputadoId(diputadoId);
        a.setTipoAsistencia(tipo);
        return a;
    }

    private VotoDiputadoResponse voto(int diputadoId, String opcion) {
        VotoDiputadoResponse v = new VotoDiputadoResponse();
        v.setDiputadoId(diputadoId);
        v.setOpcionVoto(opcion);
        return v;
    }
}
