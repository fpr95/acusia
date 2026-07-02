package cl.patria.attendance_service.service.impl;

import cl.patria.attendance_service.model.Asistencia;
import cl.patria.attendance_service.model.Sesion;
import cl.patria.attendance_service.repository.AsistenciaRepository;
import cl.patria.attendance_service.repository.SesionRepository;
import cl.patria.attendance_service.service.AttendanceService;
import cl.patria.common.sesion.AsistenciaResponse;
import cl.patria.common.sesion.SesionResponse;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class IAttendanceService implements AttendanceService {

    private static final Logger log = LoggerFactory.getLogger(IAttendanceService.class);

    private final String URL_SCRAP_SESSIONS =
            "https://opendata.camara.cl/camaradiputados/WServices/WSSala.asmx/retornarSesionesXLegislatura";
    private final String URL_SCRAP_ATTENDANCE =
            "https://opendata.camara.cl/camaradiputados/WServices/WSSala.asmx/retornarSesionAsistencia";
    private final String URL_SCRAP_LAST_LEGISLATION =
            "https://opendata.camara.cl/camaradiputados/WServices/WSLegislativo.asmx/retornarLegislaturaActual";

    @Autowired
    private SesionRepository sesionRepo;
    @Autowired
    private AsistenciaRepository asistenciaRepo;
    private final WebClient webClient;

    public IAttendanceService(WebClient webClient) {
        this.webClient = webClient;
    }

    private Sesion toEntity(SesionResponse r) {
        Sesion s = new Sesion();
        s.setId(r.getId());
        s.setLegislaturaId(r.getLegislaturaId());
        s.setNumero(r.getNumero());
        s.setTipo(r.getTipo());
        s.setEstado(r.getEstado());
        s.setFechaInicio(r.getFechaInicio());
        s.setFechaTermino(r.getFechaTermino());
        return s;
    }

    private Asistencia toEntity(AsistenciaResponse r) {
        Asistencia a = new Asistencia();
        a.setDiputadoId(r.getDiputadoId());
        a.setSesionId(r.getSesionId());
        a.setTipoAsistencia(r.getTipoAsistencia());
        return a;
    }

    private AsistenciaResponse toResponse(Asistencia a) {
        AsistenciaResponse r = new AsistenciaResponse();
        r.setDiputadoId(a.getDiputadoId());
        r.setSesionId(a.getSesionId());
        r.setTipoAsistencia(a.getTipoAsistencia());
        return r;
    }

    @Override
    public List<SesionResponse> syncSesiones(int legislaturaId) {
        List<SesionResponse> sesiones = webClient.get()
                .uri(URL_SCRAP_SESSIONS + "?prmLegislaturaId=" + legislaturaId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<SesionResponse>>() {})
                .block();

        if (sesiones != null) {
            sesiones.forEach(r -> sesionRepo.save(toEntity(r)));
        }
        return sesiones;
    }

    /*
    @Override
    public List<AsistenciaResponse> syncAsistencia(int sesionId) {
        List<AsistenciaResponse> asistencias = webClient.get()
                .uri(URL_SCRAP_ATTENDANCE + "?prmSesionId=" + sesionId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<AsistenciaResponse>>() {})
                .block();

        //List<AsistenciaResponse> asistencias = new ArrayList<>();
        if (asistencias != null) {
            asistencias.forEach(r -> asistenciaRepo.save(toEntity(r)));
        }
        return asistencias;
    }
    */


    @Override
    public List<AsistenciaResponse> syncAsistencia(int sesionId) {
        try {
            String xmlContent = webClient.get()
                    .uri(URL_SCRAP_ATTENDANCE + "?prmSesionId=" + sesionId)
                    .header(HttpHeaders.USER_AGENT, "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36")
                    .header(HttpHeaders.ACCEPT, "application/xml")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            List<AsistenciaResponse> asistencias = new ArrayList<>();

            if (xmlContent != null) {
                Document doc = Jsoup.parse(xmlContent, "", Parser.xmlParser());

                if (!sesionRepo.existsById(sesionId)) {
                    Sesion s = new Sesion();
                    s.setId(sesionId);
                    try {
                        Element sesionEl = doc.selectFirst("Sesion");
                        if (sesionEl != null) {
                            s.setLegislaturaId(sesionEl.selectFirst("LegislaturaId") != null ? Integer.parseInt(sesionEl.selectFirst("LegislaturaId").text()) : 0);
                            s.setNumero(sesionEl.selectFirst("Numero") != null ? Integer.parseInt(sesionEl.selectFirst("Numero").text()) : 0);
                            s.setTipo(sesionEl.selectFirst("Tipo") != null ? sesionEl.selectFirst("Tipo").text() : null);
                            s.setEstado(sesionEl.selectFirst("Estado") != null ? sesionEl.selectFirst("Estado").text() : null);
                            Element fechaInicioEl = sesionEl.selectFirst("FechaInicio");
                            s.setFechaInicio(fechaInicioEl != null ? LocalDateTime.parse(fechaInicioEl.text()) : null);
                            Element fechaTerminoEl = sesionEl.selectFirst("FechaTermino");
                            s.setFechaTermino(fechaTerminoEl != null ? LocalDateTime.parse(fechaTerminoEl.text()) : null);
                        }
                    } catch (Exception ex) {
                        log.warn("Could not parse Sesion metadata from attendance XML for id {}", sesionId, ex);
                    }
                    sesionRepo.save(s);
                }

                for (Element e : doc.selectXpath("//ListadoAsistencia")) {
                    AsistenciaResponse asistenciaBuffer = new AsistenciaResponse();
                    asistenciaBuffer.setSesionId(sesionId);

                    Element tipoAsistenciaElement = e.selectXpath(".//Asistencia/TipoAsistencia").first();
                    if (tipoAsistenciaElement != null) {
                        asistenciaBuffer.setTipoAsistencia(tipoAsistenciaElement.text());
                    }

                    Element idElement = e.selectXpath(".//Asistencia//Diputado/Id").first();
                    if (idElement != null) {
                        asistenciaBuffer.setDiputadoId(Integer.parseInt(idElement.text()));
                    }

                    asistencias.add(asistenciaBuffer);
                }
            }

            if (!asistencias.isEmpty()) {
                asistencias.forEach(r -> asistenciaRepo.save(toEntity(r)));
            }
            return asistencias;

        } catch (Exception e) {
            log.error("Error syncing attendance for session {}: {}", sesionId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<AsistenciaResponse> findByDiputado(int diputadoId) {
        return asistenciaRepo.findByDiputadoId(diputadoId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<AsistenciaResponse> findBySesion(int sesionId) {
        return asistenciaRepo.findBySesionId(sesionId).stream()
                .map(this::toResponse)
                .toList();
    }
}
