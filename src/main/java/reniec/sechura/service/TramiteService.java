package reniec.sechura.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reniec.sechura.domain.EstadoTramite;
import reniec.sechura.domain.Tramite;
import reniec.sechura.repository.TramiteRepository;

import java.util.List;
import java.util.UUID;

@Service
public class TramiteService {

    @Autowired
    private TramiteRepository tramiteRepository;

    public Tramite crearTramite(Tramite tramite) {
        tramite.setCodigoTramite("TRM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        tramite.setEstado(EstadoTramite.PENDIENTE);
        return tramiteRepository.save(tramite);
    }

    public List<Tramite> listarTramitesPorCiudadano(Integer idCiudadano) {
        return tramiteRepository.findByCiudadanoIdUsuario(idCiudadano);
    }

    public Tramite obtenerTramite(Integer idTramite) {
        return tramiteRepository.findById(idTramite)
                .orElseThrow(() -> new RuntimeException("Trámite no encontrado"));
    }

    public Tramite actualizarEstadoTramite(Integer idTramite, EstadoTramite nuevoEstado) {
        Tramite tramite = obtenerTramite(idTramite);
        tramite.setEstado(nuevoEstado);
        return tramiteRepository.save(tramite);
    }

    public void guardarTramite(Tramite nuevoTramite) {
        tramiteRepository.save(nuevoTramite);
    }
}
