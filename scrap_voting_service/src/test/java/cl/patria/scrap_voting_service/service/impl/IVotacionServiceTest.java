package cl.patria.scrap_voting_service.service.impl;

import cl.patria.common.votacion.VotacionResponse;
import cl.patria.common.votacion.VotoDiputadoResponse;
import cl.patria.scrap_voting_service.model.votacion.Votacion;
import cl.patria.scrap_voting_service.model.votacion.VotoDiputado;
import cl.patria.scrap_voting_service.repository.VotacionRepository;
import cl.patria.scrap_voting_service.repository.VotoDiputadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.RETURNS_SELF;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IVotacionServiceTest {

    private static final String URL_VOTACIONES =
            "https://opendata.camara.cl/camaradiputados/WServices/WSLegislativo.asmx/retornarVotacionesXAnno";
    private static final String URL_DETALLE =
            "https://opendata.camara.cl/camaradiputados/WServices/WSLegislativo.asmx/retornarVotacionDetalle";

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @Mock
    private VotacionRepository votacionRepo;

    @Mock
    private VotoDiputadoRepository votoRepo;

    @Captor
    private ArgumentCaptor<Votacion> votacionCaptor;

    @Captor
    private ArgumentCaptor<VotoDiputado> votoDiputadoCaptor;

    private IVotacionService service;

    @BeforeEach
    void setUp() {
        service = new IVotacionService(webClient);
        ReflectionTestUtils.setField(service, "votacionRepo", votacionRepo);
        ReflectionTestUtils.setField(service, "votoRepo", votoRepo);
        lenient().doReturn(requestHeadersUriSpec).when(webClient).get();
    }

    private void mockFetchXml(String url, String xml) {
        WebClient.RequestHeadersSpec<?> spec = mock(WebClient.RequestHeadersSpec.class, RETURNS_SELF);
        WebClient.ResponseSpec responseSpec = mock();
        doReturn(spec).when(requestHeadersUriSpec).uri(url);
        doReturn(responseSpec).when(spec).retrieve();
        given(responseSpec.bodyToMono(String.class)).willReturn(Mono.justOrEmpty(xml));
    }

    // ── getVotacionesByAnno ─────────────────────────────────────────────────────

    @Test
    void getVotacionesByAnno_shouldReturnVotaciones() {
        String xml = """
                <Votaciones>
                  <Votacion>
                    <Id>89242</Id>
                    <Descripcion>Test votacion</Descripcion>
                    <Fecha>2024-01-15T10:00:00</Fecha>
                    <TotalSi>10</TotalSi>
                    <TotalNo>5</TotalNo>
                    <TotalAbstencion>2</TotalAbstencion>
                    <TotalDispensado>1</TotalDispensado>
                    <Quorum>Simple</Quorum>
                    <Resultado>Aprobado</Resultado>
                    <Tipo>Proyecto de Ley</Tipo>
                  </Votacion>
                </Votaciones>""";
        mockFetchXml(URL_VOTACIONES + "?prmAnno=2024", xml);
        given(votacionRepo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<VotacionResponse> result = service.getVotacionesByAnno(2024);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(89242);
        assertThat(result.get(0).getDescripcion()).isEqualTo("Test votacion");
        assertThat(result.get(0).getResultado()).isEqualTo("Aprobado");
        verify(votacionRepo).save(votacionCaptor.capture());
        assertThat(votacionCaptor.getValue().getId()).isEqualTo(89242);
    }

    @Test
    void getVotacionesByAnno_shouldReturnEmpty_whenXmlNull() {
        mockFetchXml(URL_VOTACIONES + "?prmAnno=2024", null);

        List<VotacionResponse> result = service.getVotacionesByAnno(2024);

        assertThat(result).isEmpty();
        verifyNoInteractions(votacionRepo);
    }

    @Test
    void getVotacionesByAnno_shouldReturnEmpty_whenXmlEmpty() {
        mockFetchXml(URL_VOTACIONES + "?prmAnno=2024", "<Votaciones/>");

        List<VotacionResponse> result = service.getVotacionesByAnno(2024);

        assertThat(result).isEmpty();
        verifyNoInteractions(votacionRepo);
    }

    // ── getVotacionDetalle ──────────────────────────────────────────────────────

    @Test
    void getVotacionDetalle_shouldReturnVotos_whenParentExists() {
        String xml = """
                <VotacionDetalle>
                  <Votos>
                    <Voto>
                      <Diputado><Id>1</Id></Diputado>
                      <OpcionVoto Valor="1">Afirmativo</OpcionVoto>
                    </Voto>
                    <Voto>
                      <Diputado><Id>2</Id></Diputado>
                      <OpcionVoto Valor="0">En Contra</OpcionVoto>
                    </Voto>
                  </Votos>
                </VotacionDetalle>""";
        mockFetchXml(URL_DETALLE + "?prmVotacionId=200", xml);
        given(votacionRepo.existsById(200)).willReturn(true);
        given(votoRepo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<VotoDiputadoResponse> result = service.getVotacionDetalle(200);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getDiputadoId()).isEqualTo(1);
        assertThat(result.get(0).getOpcionVoto()).isEqualTo("Afirmativo");
        assertThat(result.get(1).getDiputadoId()).isEqualTo(2);
        assertThat(result.get(1).getOpcionVoto()).isEqualTo("En Contra");
        verify(votacionRepo, never()).save(any());
    }

    @Test
    void getVotacionDetalle_shouldCreateParentAndReturnVotos() {
        String xml = """
                <VotacionDetalle>
                  <Votacion>
                    <Id>200</Id>
                    <Descripcion>Ley de prueba</Descripcion>
                    <Fecha>2024-06-15T10:00:00</Fecha>
                    <TotalSi>10</TotalSi>
                    <TotalNo>5</TotalNo>
                    <TotalAbstencion>2</TotalAbstencion>
                    <TotalDispensado>1</TotalDispensado>
                    <Quorum>Simple</Quorum>
                    <Resultado>Aprobado</Resultado>
                    <Tipo>Proyecto de Ley</Tipo>
                  </Votacion>
                  <Votos>
                    <Voto>
                      <Diputado><Id>1</Id></Diputado>
                      <OpcionVoto Valor="1">Afirmativo</OpcionVoto>
                    </Voto>
                  </Votos>
                </VotacionDetalle>""";
        mockFetchXml(URL_DETALLE + "?prmVotacionId=200", xml);
        given(votacionRepo.existsById(200)).willReturn(false);
        given(votacionRepo.save(any())).willAnswer(inv -> inv.getArgument(0));
        given(votoRepo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<VotoDiputadoResponse> result = service.getVotacionDetalle(200);

        assertThat(result).hasSize(1);
        verify(votacionRepo).save(votacionCaptor.capture());
        assertThat(votacionCaptor.getValue().getId()).isEqualTo(200);
        assertThat(votacionCaptor.getValue().getDescripcion()).isEqualTo("Ley de prueba");
        assertThat(votacionCaptor.getValue().getResultado()).isEqualTo("Aprobado");
    }

    @Test
    void getVotacionDetalle_shouldHandleNullOpcionVoto() {
        String xml = """
                <VotacionDetalle>
                  <Votos>
                    <Voto>
                      <Diputado><Id>1</Id></Diputado>
                      <OpcionVoto Valor="3">Dispensado</OpcionVoto>
                    </Voto>
                  </Votos>
                </VotacionDetalle>""";
        mockFetchXml(URL_DETALLE + "?prmVotacionId=200", xml);
        given(votacionRepo.existsById(200)).willReturn(true);
        given(votoRepo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<VotoDiputadoResponse> result = service.getVotacionDetalle(200);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOpcionVoto()).isNull();
    }

    @Test
    void getVotacionDetalle_shouldReturnEmpty_whenXmlNull() {
        mockFetchXml(URL_DETALLE + "?prmVotacionId=999", null);

        List<VotoDiputadoResponse> result = service.getVotacionDetalle(999);

        assertThat(result).isEmpty();
        verifyNoInteractions(votacionRepo);
        verifyNoInteractions(votoRepo);
    }

    // ── syncVotacion ────────────────────────────────────────────────────────────

    @Test
    void syncVotacion_shouldReturnVotos() {
        String xml = """
                <VotacionDetalle>
                  <Votos>
                    <Voto>
                      <Diputado><Id>1</Id></Diputado>
                      <OpcionVoto Valor="1">Afirmativo</OpcionVoto>
                    </Voto>
                  </Votos>
                </VotacionDetalle>""";
        mockFetchXml(URL_DETALLE + "?prmVotacionId=200", xml);
        given(votacionRepo.existsById(200)).willReturn(true);
        given(votoRepo.save(any())).willAnswer(inv -> inv.getArgument(0));

        List<VotoDiputadoResponse> result = service.syncVotacion(200);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDiputadoId()).isEqualTo(1);
    }

    @Test
    void syncVotacion_shouldReturnEmpty_onException() {
        doThrow(new RuntimeException("Connection failed")).when(requestHeadersUriSpec).uri(anyString());

        List<VotoDiputadoResponse> result = service.syncVotacion(999);

        assertThat(result).isEmpty();
    }

    // ── getVotacionById ─────────────────────────────────────────────────────────

    @Test
    void getVotacionById_shouldReturnVotacion_whenFound() {
        Votacion v = new Votacion();
        v.setId(89242);
        v.setDescripcion("Test");
        v.setFecha(LocalDateTime.of(2024, 1, 15, 10, 0));
        v.setResultado("Aprobado");
        given(votacionRepo.findById(89242)).willReturn(Optional.of(v));

        Optional<VotacionResponse> result = service.getVotacionById(89242);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(89242);
        assertThat(result.get().getDescripcion()).isEqualTo("Test");
        assertThat(result.get().getResultado()).isEqualTo("Aprobado");
    }

    @Test
    void getVotacionById_shouldReturnEmpty_whenNotFound() {
        given(votacionRepo.findById(999)).willReturn(Optional.empty());

        Optional<VotacionResponse> result = service.getVotacionById(999);

        assertThat(result).isEmpty();
    }
}
