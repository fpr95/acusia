package cl.patria.attendance_service.service.impl;

import cl.patria.attendance_service.model.Asistencia;
import cl.patria.attendance_service.model.Sesion;
import cl.patria.attendance_service.repository.AsistenciaRepository;
import cl.patria.attendance_service.repository.SesionRepository;
import cl.patria.common.sesion.AsistenciaResponse;
import cl.patria.common.sesion.SesionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IAttendanceServiceTest {

    @Mock private WebClient webClient;
    @Mock private SesionRepository sesionRepo;
    @Mock private AsistenciaRepository asistenciaRepo;

    private IAttendanceService service;

    private static final String SCRAP_URL = "http://scrap:8080";

    @BeforeEach
    void setUp() {
        service = new IAttendanceService(webClient);
        ReflectionTestUtils.setField(service, "scrapUrl", SCRAP_URL);
        ReflectionTestUtils.setField(service, "sesionRepo", sesionRepo);
        ReflectionTestUtils.setField(service, "asistenciaRepo", asistenciaRepo);
    }

    private void stubWebClientGet(Object monoBlockResult) {
        WebClient.RequestHeadersUriSpec uriSpec = mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
        Mono mono = mock(Mono.class);

        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(mono);
        when(mono.block()).thenReturn(monoBlockResult);
    }

    private static SesionResponse createSesionResponse(int id, int legislaturaId) {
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

    private static AsistenciaResponse createAsistenciaResponse(int diputadoId, int sesionId, String tipoAsistencia) {
        AsistenciaResponse r = new AsistenciaResponse();
        r.setDiputadoId(diputadoId);
        r.setSesionId(sesionId);
        r.setTipoAsistencia(tipoAsistencia);
        return r;
    }

    private static Asistencia createAsistencia(int diputadoId, int sesionId, String tipoAsistencia) {
        Asistencia a = new Asistencia();
        a.setDiputadoId(diputadoId);
        a.setSesionId(sesionId);
        a.setTipoAsistencia(tipoAsistencia);
        return a;
    }

    // -----------------------------------------------------------------------
    // syncSesiones(int legislaturaId)
    // -----------------------------------------------------------------------
    @Nested
    class SyncSesionesTests {

        @Test
        void shouldReturnListAndSaveAllWhenWebClientReturnsSesiones() {
            List<SesionResponse> expected = List.of(
                    createSesionResponse(1, 100),
                    createSesionResponse(2, 100)
            );
            stubWebClientGet(expected);

            List<SesionResponse> result = service.syncSesiones(100);

            assertThat(result).isSameAs(expected);
            ArgumentCaptor<Sesion> captor = ArgumentCaptor.forClass(Sesion.class);
            verify(sesionRepo, times(2)).save(captor.capture());
            List<Sesion> saved = captor.getAllValues();
            assertThat(saved.get(0).getId()).isEqualTo(1);
            assertThat(saved.get(0).getLegislaturaId()).isEqualTo(100);
            assertThat(saved.get(1).getId()).isEqualTo(2);
            assertThat(saved.get(1).getLegislaturaId()).isEqualTo(100);
        }

        @Test
        void shouldReturnNullWhenWebClientReturnsNull() {
            stubWebClientGet(null);

            List<SesionResponse> result = service.syncSesiones(100);

            assertThat(result).isNull();
            verify(sesionRepo, never()).save(any());
        }

        @Test
        void shouldReturnEmptyListWhenWebClientReturnsEmptyList() {
            stubWebClientGet(List.of());

            List<SesionResponse> result = service.syncSesiones(100);

            assertThat(result).isEmpty();
            verify(sesionRepo, never()).save(any());
        }
    }

    // -----------------------------------------------------------------------
    // syncAsistencia(int sesionId)
    // -----------------------------------------------------------------------
    @Nested
    class SyncAsistenciaTests {

        @Test
        void shouldReturnListAndSaveAllWhenWebClientReturnsAsistencias() {
            List<AsistenciaResponse> expected = List.of(
                    createAsistenciaResponse(10, 1, "Presente"),
                    createAsistenciaResponse(20, 1, "Ausente")
            );
            stubWebClientGet(expected);

            List<AsistenciaResponse> result = service.syncAsistencia(1);

            assertThat(result).isSameAs(expected);
            ArgumentCaptor<Asistencia> captor = ArgumentCaptor.forClass(Asistencia.class);
            verify(asistenciaRepo, times(2)).save(captor.capture());
            List<Asistencia> saved = captor.getAllValues();
            assertThat(saved.get(0).getDiputadoId()).isEqualTo(10);
            assertThat(saved.get(0).getSesionId()).isEqualTo(1);
            assertThat(saved.get(0).getTipoAsistencia()).isEqualTo("Presente");
            assertThat(saved.get(1).getDiputadoId()).isEqualTo(20);
            assertThat(saved.get(1).getSesionId()).isEqualTo(1);
            assertThat(saved.get(1).getTipoAsistencia()).isEqualTo("Ausente");
        }

        @Test
        void shouldReturnNullWhenWebClientReturnsNull() {
            stubWebClientGet(null);

            List<AsistenciaResponse> result = service.syncAsistencia(1);

            assertThat(result).isNull();
            verify(asistenciaRepo, never()).save(any());
        }

        @Test
        void shouldReturnEmptyListWhenWebClientReturnsEmptyList() {
            stubWebClientGet(List.of());

            List<AsistenciaResponse> result = service.syncAsistencia(1);

            assertThat(result).isEmpty();
            verify(asistenciaRepo, never()).save(any());
        }
    }

    // -----------------------------------------------------------------------
    // findByDiputado(int diputadoId)
    // -----------------------------------------------------------------------
    @Nested
    class FindByDiputadoTests {

        @Test
        void shouldReturnMappedResponsesWhenRepositoryHasResults() {
            when(asistenciaRepo.findByDiputadoId(10)).thenReturn(List.of(
                    createAsistencia(10, 1, "Presente"),
                    createAsistencia(10, 2, "Ausente")
            ));

            List<AsistenciaResponse> result = service.findByDiputado(10);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getDiputadoId()).isEqualTo(10);
            assertThat(result.get(0).getSesionId()).isEqualTo(1);
            assertThat(result.get(0).getTipoAsistencia()).isEqualTo("Presente");
            assertThat(result.get(1).getDiputadoId()).isEqualTo(10);
            assertThat(result.get(1).getSesionId()).isEqualTo(2);
            assertThat(result.get(1).getTipoAsistencia()).isEqualTo("Ausente");
        }

        @Test
        void shouldReturnEmptyListWhenRepositoryReturnsEmpty() {
            when(asistenciaRepo.findByDiputadoId(999)).thenReturn(List.of());

            List<AsistenciaResponse> result = service.findByDiputado(999);

            assertThat(result).isEmpty();
        }
    }

    // -----------------------------------------------------------------------
    // findBySesion(int sesionId)
    // -----------------------------------------------------------------------
    @Nested
    class FindBySesionTests {

        @Test
        void shouldReturnMappedResponsesWhenRepositoryHasResults() {
            when(asistenciaRepo.findBySesionId(1)).thenReturn(List.of(
                    createAsistencia(10, 1, "Presente"),
                    createAsistencia(20, 1, "Ausente")
            ));

            List<AsistenciaResponse> result = service.findBySesion(1);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getDiputadoId()).isEqualTo(10);
            assertThat(result.get(0).getSesionId()).isEqualTo(1);
            assertThat(result.get(0).getTipoAsistencia()).isEqualTo("Presente");
            assertThat(result.get(1).getDiputadoId()).isEqualTo(20);
            assertThat(result.get(1).getSesionId()).isEqualTo(1);
            assertThat(result.get(1).getTipoAsistencia()).isEqualTo("Ausente");
        }

        @Test
        void shouldReturnEmptyListWhenRepositoryReturnsEmpty() {
            when(asistenciaRepo.findBySesionId(999)).thenReturn(List.of());

            List<AsistenciaResponse> result = service.findBySesion(999);

            assertThat(result).isEmpty();
        }
    }
}
