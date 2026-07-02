package cl.patria.notification_service.service.impl;

import cl.patria.common.diputado.DiputadoResponse;
import cl.patria.common.notificacion.NotificacionResponse;
import cl.patria.common.sesion.AsistenciaResponse;
import cl.patria.common.sesion.SesionResponse;
import cl.patria.common.votacion.VotacionResponse;
import cl.patria.common.votacion.VotoDiputadoResponse;
import cl.patria.notification_service.model.Notificacion;
import cl.patria.notification_service.model.dto.DiputadoDTO;
import cl.patria.notification_service.model.dto.DistritoDTO;
import cl.patria.notification_service.model.dto.JuicyNotificationDTO;
import cl.patria.notification_service.model.dto.ProfileDTO;
import cl.patria.notification_service.repository.NotificacionRepository;
import cl.patria.notification_service.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class INotificationService implements NotificationService {

    @Value("${exe.deputy-profile.service.url}")
    private String profileUrl;
    @Value("${attendance.service.url}")
    private String attendanceUrl;
    @Value("${voting.service.url}")
    private String votingUrl;

    @Value("${exe.scrap-deputies.service.url}")
    private String exeDeputiesUrl;
    @Value("${exe.scrap-locations.service.url}")
    private String exeLocationsUrl;
    @Value("${exe.deputy-profile.service.url}")
    private String exeProfileUrl;
    @Value("${legislations.legislation.current}")
    private Integer legislaturaActual;

    @Autowired
    private NotificacionRepository repo;
    private final WebClient webClient;

    public INotificationService(WebClient webClient) {
        this.webClient = webClient;
    }

    private NotificacionResponse toResponse(Notificacion n) {
        NotificacionResponse r = new NotificacionResponse();
        r.setId(n.getId());
        r.setTipo(n.getTipo());
        r.setDiputadoId(n.getDiputadoId());
        r.setNombreDiputado(n.getNombreDiputado());
        r.setDescripcion(n.getDescripcion());
        r.setFechaEvento(n.getFechaEvento());
        r.setFechaCreacion(n.getFechaCreacion());
        r.setUrlDetalle(n.getUrlDetalle());
        return r;
    }

    private Map<Integer, String> cargarNombresDiputados() {
        List<DiputadoResponse> diputados = webClient.get()
                .uri(profileUrl + "/api/v1/profile/diputados")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<DiputadoResponse>>() {})
                .onErrorReturn(List.of())
                .block();
        if (diputados == null) return Map.of();
        return diputados.stream()
                .collect(Collectors.toMap(DiputadoResponse::getDiputadoId, DiputadoResponse::getNombreCompleto));
    }
    
    private Integer obtenerIdDistrito(String comuna){
        String distritosRawJson = webClient.get()
                .uri(exeLocationsUrl + "/api/v1/scrap/distritos")
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(distritosRawJson);
            JsonNode contentArray = root.get("content");
            List<DistritoDTO> distritos = new ArrayList<>();
            if (contentArray != null && contentArray.isArray()) {
                for (JsonNode element : contentArray) {
                    distritos.add(mapper.treeToValue(element, DistritoDTO.class));
                }
            }

            for(DistritoDTO d:distritos){
                try {
                    if ( d.getComunas().stream().anyMatch(n -> Objects.equals(n.getNombre(), comuna.toUpperCase(Locale.ROOT))) )
                        return d.getId();
                } catch (Exception ex) {
                    //TODO: delete debug print
                    System.out.println(ex.getMessage());
                    throw ex;
                }
            }
            return null;

        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize distritos from scraper", e);
        }
    }

    // Deputies queries -------------------------------------------------------------------------------------------------

    @Override
    public List<DiputadoResponse> getDiputados() {
        return webClient.get()
                .uri(profileUrl + "/api/v1/profile/diputados")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<DiputadoResponse>>() {})
                .block();
    }

    @Override
    public DiputadoResponse getDiputadoById(int id) {
        return webClient.get()
                .uri(profileUrl + "/api/v1/profile/diputados/" + id)
                .retrieve()
                .bodyToMono(DiputadoResponse.class)
                .block();
    }

    @Override
    public List<DiputadoResponse> getDiputadosByDistrito(int distritoNum) {
        return webClient.get()
                .uri(profileUrl + "/api/v1/profile/diputados/distrito/" + distritoNum)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<DiputadoResponse>>() {})
                .block();
    }

    @Override
    public List<DiputadoResponse> getDiputadosByPartido(String aliasPartido) {
        return webClient.get()
                .uri(profileUrl + "/api/v1/profile/diputados/partido/" + aliasPartido)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<DiputadoResponse>>() {})
                .block();
    }

    @Override
    public List<DiputadoResponse> syncDiputados() {
        return webClient.get()
                .uri(profileUrl + "/api/v1/profile/diputados/sync")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<DiputadoResponse>>() {})
                .block();
    }










    // Deputies queries but with Exe's scrappers ----------------------------------------------------------------------

    @Override
    public List<DiputadoDTO> getDiputadosExe() {
        String rawJson = webClient.get()
                .uri(exeDeputiesUrl + "/api/v1/scrap/diputados")
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(rawJson);
            JsonNode contentArray = root.get("content");
            List<DiputadoDTO> diputados = new ArrayList<>();
            if (contentArray != null && contentArray.isArray()) {
                for (JsonNode element : contentArray) {
                    diputados.add(mapper.treeToValue(element, DiputadoDTO.class));
                }
            }
            return diputados;
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize diputados from scraper", e);
        }
    }


    @Override
    public List<VotoDiputadoResponse> getVotacionesWithDeputyId(int idDiputado){
        ProfileDTO profile = getProfilePorDiputadoIdExe(idDiputado);
        if(profile != null){
            return webClient.get()
                    .uri(votingUrl + "/api/v1/voting/diputado/" + profile.getId())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<VotoDiputadoResponse>>() {})
                    .block();
        }
        return Collections.emptyList();
    }


    @Override
    public List<VotoDiputadoResponse> getAsistenciasWithDeputyId(int idDiputado){
        ProfileDTO profile = getProfilePorDiputadoIdExe(idDiputado);
        if(profile != null){
            return webClient.get()
                    .uri(attendanceUrl + "/api/v1/attendance/diputado/" + profile.getId())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<VotoDiputadoResponse>>() {})
                    .block();
        }
        return Collections.emptyList();
    }

    private ProfileDTO getProfilePorDiputadoIdExe(int idDiputado) {
        return webClient.get()
                .uri(exeProfileUrl + "/api/v1/profiles/" + idDiputado)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ProfileDTO>() {})
                .block();
    }












    // Notification queries -------------------------------------------------------------------------------------------

    @Override
    public List<NotificacionResponse> findAll() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<NotificacionResponse> findByDiputado(int diputadoId) {
        return repo.findByDiputadoId(diputadoId).stream().map(this::toResponse).toList();
    }

    @Override
    public List<NotificacionResponse> findByDiputadoAndTipo(int diputadoId, String tipo) {
        return repo.findByDiputadoIdAndTipo(diputadoId, tipo).stream().map(this::toResponse).toList();
    }

    // Generación -----------------------------------------------------------------------------------------------------

    @Override
    public List<NotificacionResponse> generarAsistencia(int sesionId) {
        List<AsistenciaResponse> asistencias = webClient.get()
                .uri(attendanceUrl + "/api/v1/attendance/sync/sesion/" + sesionId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<AsistenciaResponse>>() {})
                .onErrorReturn(List.of())
                .block();

        if (asistencias == null || asistencias.isEmpty()) return List.of();

        Map<Integer, String> nombres = cargarNombresDiputados();
        List<NotificacionResponse> creadas = new ArrayList<>();

        for (AsistenciaResponse a : asistencias) {
            if (repo.existsByTipoAndDiputadoIdAndEventoRefId("ASISTENCIA", a.getDiputadoId(), sesionId)) continue;

            Notificacion n = new Notificacion();
            n.setTipo("ASISTENCIA");
            n.setDiputadoId(a.getDiputadoId());
            n.setNombreDiputado(nombres.getOrDefault(a.getDiputadoId(), "Diputado #" + a.getDiputadoId()));
            n.setDescripcion("Sesión #" + sesionId + " — " + a.getTipoAsistencia());
            n.setFechaEvento(null);
            n.setFechaCreacion(LocalDateTime.now());
            n.setEventoRefId(sesionId);
            creadas.add(toResponse(repo.save(n)));
        }
        return creadas;
    }

    @Override
    public List<NotificacionResponse> generarVotacion(int votacionId) {
        List<VotoDiputadoResponse> votos = webClient.get()
                .uri(votingUrl + "/api/v1/voting/sync/votacion/" + votacionId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<VotoDiputadoResponse>>() {})
                .onErrorReturn(List.of())
                .block();

        if (votos == null || votos.isEmpty()) return List.of();

        VotacionResponse votacion = webClient.get()
                .uri(votingUrl + "/api/v1/voting/" + votacionId)
                .retrieve()
                .bodyToMono(VotacionResponse.class)
                .onErrorReturn(new VotacionResponse())
                .block();

        Map<Integer, String> nombres = cargarNombresDiputados();
        List<NotificacionResponse> creadas = new ArrayList<>();

        for (VotoDiputadoResponse voto : votos) {
            if (repo.existsByTipoAndDiputadoIdAndEventoRefId("VOTACION", voto.getDiputadoId(), votacionId)) continue;

            String opcion = voto.getOpcionVoto() != null ? voto.getOpcionVoto() : "Sin registro";
            String desc = (votacion != null && votacion.getDescripcion() != null)
                    ? votacion.getDescripcion() + " — " + opcion
                    : "Votación #" + votacionId + " — " + opcion;

            Notificacion n = new Notificacion();
            n.setTipo("VOTACION");
            n.setDiputadoId(voto.getDiputadoId());
            n.setNombreDiputado(nombres.getOrDefault(voto.getDiputadoId(), "Diputado #" + voto.getDiputadoId()));
            n.setDescripcion(desc);
            n.setFechaEvento(votacion != null ? votacion.getFecha() : null);
            n.setFechaCreacion(LocalDateTime.now());
            n.setEventoRefId(votacionId);
            creadas.add(toResponse(repo.save(n)));
        }
        return creadas;
    }









    private List<SesionResponse> getSesiones(Integer legislaturaId){
        List<SesionResponse> sesiones = webClient.get()
                .uri(attendanceUrl + "/api/v1/attendance/sync/legislatura/" + legislaturaId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<SesionResponse>>() {})
                .block();
        return sesiones;
    }


    @Override
    public List<JuicyNotificationDTO> generarNotificacionesPrincipales(String comuna){
        List<DiputadoResponse> diputados;
        List<SesionResponse> sesiones;
        List<Integer> idSesiones = new ArrayList<>();
        List<SesionResponse> sesionesCitadas = new ArrayList<>();
        List<JuicyNotificationDTO> notificationList = new ArrayList<>();
        Map<String, String> asistenciasPorDitadoDelDistrito = new HashMap<>();
        Integer nroDitrito = obtenerIdDistrito(comuna);

        if (nroDitrito != null) {

            diputados = getDiputadosByDistrito(nroDitrito);
            sesiones = getSesiones(legislaturaActual);
            Collections.reverse(sesiones);

            if (!diputados.isEmpty() && !sesiones.isEmpty()){

                for(SesionResponse s:sesiones){
                    if (Objects.equals(s.getEstado(), "Citada")) {
                        sesionesCitadas.add(s);
                    } else {
                        idSesiones.add(s.getId());
                        if (idSesiones.size() == 3)
                            break;
                    }
                }

                for(Integer i:idSesiones){
                    List<NotificacionResponse> l = generarAsistencia(i);
                    for(NotificacionResponse nr:l){
                        if(diputados.stream().map(d -> d.getDiputadoId()==nr.getDiputadoId()).findAny().get()){
                            asistenciasPorDitadoDelDistrito.put(diputados.stream().map(d -> d.getNombreCompleto()).toString(), nr.getDescripcion().substring(nr.getDescripcion().indexOf("- ") + 1));

                            //TODO: Delete debug print
                            System.out.println(asistenciasPorDitadoDelDistrito);
                        }
                    }
                }
            }
        }


        return notificationList;
    }
}
