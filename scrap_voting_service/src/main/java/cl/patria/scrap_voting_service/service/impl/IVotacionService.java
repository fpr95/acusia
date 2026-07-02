package cl.patria.scrap_voting_service.service.impl;

import cl.patria.common.votacion.VotacionResponse;
import cl.patria.common.votacion.VotoDiputadoResponse;
import cl.patria.scrap_voting_service.model.votacion.Votacion;
import cl.patria.scrap_voting_service.model.votacion.VotoDiputado;
import cl.patria.scrap_voting_service.repository.VotacionRepository;
import cl.patria.scrap_voting_service.repository.VotoDiputadoRepository;
import cl.patria.scrap_voting_service.service.VotacionService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class IVotacionService implements VotacionService {

    private static final Logger log = LoggerFactory.getLogger(IVotacionService.class);

    private static final String URL_VOTACIONES =
            "https://opendata.camara.cl/camaradiputados/WServices/WSLegislativo.asmx/retornarVotacionesXAnno";
    private static final String URL_DETALLE =
            "https://opendata.camara.cl/camaradiputados/WServices/WSLegislativo.asmx/retornarVotacionDetalle";

    @Autowired
    private VotacionRepository votacionRepo;
    @Autowired
    private VotoDiputadoRepository votoRepo;

    private final WebClient webClient;

    public IVotacionService(WebClient webClient) {
        this.webClient = webClient;
    }

    private String fetch(String url) {
        try {
            return webClient.get()
                    .uri(url)
                    .header(HttpHeaders.USER_AGENT, "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            System.out.println("Error fetching " + url + ": " + e.getMessage());
            return null;
        }
    }

    private VotacionResponse toResponse(Votacion v) {
        VotacionResponse r = new VotacionResponse();
        r.setId(v.getId());
        r.setDescripcion(v.getDescripcion());
        r.setFecha(v.getFecha());
        r.setTotalSi(v.getTotalSi());
        r.setTotalNo(v.getTotalNo());
        r.setTotalAbstencion(v.getTotalAbstencion());
        r.setTotalDispensado(v.getTotalDispensado());
        r.setQuorum(v.getQuorum());
        r.setResultado(v.getResultado());
        r.setTipo(v.getTipo());
        return r;
    }

    private VotoDiputadoResponse toResponse(VotoDiputado v) {
        VotoDiputadoResponse r = new VotoDiputadoResponse();
        r.setDiputadoId(v.getDiputadoId());
        r.setVotacionId(v.getVotacionId());
        r.setOpcionVoto(v.getOpcionVoto());
        return r;
    }

    @Override
    public List<VotacionResponse> getVotacionesByAnno(int anno) {
        String xml = fetch(URL_VOTACIONES + "?prmAnno=" + anno);
        List<VotacionResponse> result = new ArrayList<>();
        if (xml != null) {
            Document doc = Jsoup.parse(xml, "", Parser.xmlParser());
            for (Element e : doc.selectXpath("//Votacion")) {
                Votacion v = new Votacion();
                v.setId(Integer.parseInt(e.selectFirst("Id").text()));
                v.setDescripcion(e.selectFirst("Descripcion").text());
                v.setFecha(LocalDateTime.parse(e.selectFirst("Fecha").text()));
                v.setTotalSi(Integer.parseInt(e.selectFirst("TotalSi").text()));
                v.setTotalNo(Integer.parseInt(e.selectFirst("TotalNo").text()));
                v.setTotalAbstencion(Integer.parseInt(e.selectFirst("TotalAbstencion").text()));
                v.setTotalDispensado(Integer.parseInt(e.selectFirst("TotalDispensado").text()));
                v.setQuorum(e.selectFirst("Quorum").text());
                v.setResultado(e.selectFirst("Resultado").text());
                v.setTipo(e.selectFirst("Tipo").text());
                result.add(toResponse(votacionRepo.save(v)));
            }
        }
        return result;
    }




    @Override
    public List<VotoDiputadoResponse> getVotacionDetalle(int votacionId) {
        String xml = fetch(URL_DETALLE + "?prmVotacionId=" + votacionId);
        List<VotoDiputadoResponse> result = new ArrayList<>();
        if (xml != null) {
            Document doc = Jsoup.parse(xml, "", Parser.xmlParser());

            if (!votacionRepo.existsById(votacionId)) {
                Votacion v = new Votacion();
                v.setId(votacionId);
                try {
                    Element parent = doc.selectFirst("Votacion");
                    if (parent != null) {
                        v.setDescripcion(parent.selectFirst("Descripcion") != null ? parent.selectFirst("Descripcion").text() : null);
                        Element fechaEl = parent.selectFirst("Fecha");
                        v.setFecha(fechaEl != null ? LocalDateTime.parse(fechaEl.text()) : null);
                        v.setTotalSi(parent.selectFirst("TotalSi") != null ? Integer.parseInt(parent.selectFirst("TotalSi").text()) : 0);
                        v.setTotalNo(parent.selectFirst("TotalNo") != null ? Integer.parseInt(parent.selectFirst("TotalNo").text()) : 0);
                        v.setTotalAbstencion(parent.selectFirst("TotalAbstencion") != null ? Integer.parseInt(parent.selectFirst("TotalAbstencion").text()) : 0);
                        v.setTotalDispensado(parent.selectFirst("TotalDispensado") != null ? Integer.parseInt(parent.selectFirst("TotalDispensado").text()) : 0);
                        v.setQuorum(parent.selectFirst("Quorum") != null ? parent.selectFirst("Quorum").text() : null);
                        v.setResultado(parent.selectFirst("Resultado") != null ? parent.selectFirst("Resultado").text() : null);
                        v.setTipo(parent.selectFirst("Tipo") != null ? parent.selectFirst("Tipo").text() : null);
                    }
                } catch (Exception e) {
                    log.warn("Could not parse Votacion metadata from detalle XML for id {}", votacionId, e);
                }
                votacionRepo.save(v);
            }

            for (Element e : doc.selectXpath("//Voto")) {
                VotoDiputado vd = new VotoDiputado();
                vd.setDiputadoId(Integer.parseInt(e.selectFirst("Diputado > Id").text()));
                vd.setVotacionId(votacionId);
                String opcion = e.selectFirst("OpcionVoto").text();
                vd.setOpcionVoto("3".equals(e.selectFirst("OpcionVoto").attr("Valor")) ? null : opcion);
                result.add(toResponse(votoRepo.save(vd)));
            }
        }
        return result;
    }

    @Override
    public List<VotoDiputadoResponse> syncVotacion(int votacionId) {
        try {
            return getVotacionDetalle(votacionId);
        } catch (Exception e) {
            log.error("Error syncing voting for votacion {}: {}", votacionId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<VotacionResponse> getVotacionById(int votacionId) {
        return votacionRepo.findById(votacionId).map(this::toResponse);
    }
}
