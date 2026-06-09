package reniec.sechura.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import reniec.sechura.domain.Ciudadano;
import reniec.sechura.domain.TipoTramite;
import reniec.sechura.domain.Tramite;
import reniec.sechura.domain.EstadoTramite;
import reniec.sechura.service.TramiteService;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/tramites")
public class TramiteController {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private TramiteService tramiteService;

    @Transactional
    @PostMapping("/registrar-completo")
    public ResponseEntity<?> registrarTramiteCompleto(@RequestBody Map<String, Object> datos, HttpSession session) {
        try {
            System.out.println("=== PROCESANDO TRÁMITE ===");
            
            // 1. Obtener ID Ciudadano desde JSON o desde la Sesión
            Integer idCiudadano = null;
            if (datos.get("idCiudadano") != null) {
                idCiudadano = Integer.valueOf(datos.get("idCiudadano").toString());
            } else {
                Ciudadano sesionCiudadano = (Ciudadano) session.getAttribute("ciudadanoLogueado");
                if (sesionCiudadano != null) {
                    idCiudadano = sesionCiudadano.getIdUsuario(); // Ajusta según tu método getId()
                }
            }

            if (idCiudadano == null || datos.get("idTipoTramite") == null) {
                return ResponseEntity.badRequest().body("Error: No se pudo identificar al ciudadano o el tipo de trámite.");
            }

            Integer idTipoTramite = Integer.valueOf(datos.get("idTipoTramite").toString());
            String fecha = datos.getOrDefault("fecha", "N/A").toString();
            String hora = datos.getOrDefault("hora", "N/A").toString();

            // 2. Enlazado de entidades
            Ciudadano ciudadanoRef = entityManager.getReference(Ciudadano.class, idCiudadano);
            TipoTramite tipoRef = entityManager.getReference(TipoTramite.class, idTipoTramite);

            // 3. Creación y guardado
            String codigoGenerado = "REF-" + (int)(Math.random() * 900000 + 100000);
            
            Tramite nuevoTramite = new Tramite();
            nuevoTramite.setCiudadano(ciudadanoRef);
            nuevoTramite.setTipoTramite(tipoRef);
            nuevoTramite.setCodigoTramite(codigoGenerado);
            nuevoTramite.setObservaciones("Cita: " + fecha + " a las " + hora);
            nuevoTramite.setEstado(EstadoTramite.PENDIENTE);

            tramiteService.guardarTramite(nuevoTramite);

            Map<String, Object> response = new HashMap<>(); 
            response.put("exito", true);
            response.put("codigo", codigoGenerado);
            response.put("mensaje", "Trámite registrado correctamente");

return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error en el servidor: " + e.getMessage());
        }
    }
}