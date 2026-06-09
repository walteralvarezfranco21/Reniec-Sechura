package reniec.sechura.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reniec.sechura.domain.ValidacionFacialRequest;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/biometria")
public class BiometriaController {

    @PostMapping("/validar")
    public ResponseEntity<Map<String, Object>> validarRostro(@RequestBody ValidacionFacialRequest request) {
        Map<String, Object> respuesta = new HashMap<>();
        
        try {
            // Imprime en la consola de Git Bash para verificar que la foto y el DNI lleguen con éxito
            System.out.println("=================================================");
            System.out.println("PROCESANDO VALIDACIÓN BIOFACIAL");
            System.out.println("DNI evaluado: " + request.getDni());
            System.out.println("Tamaño de imagen Base64 recibido: " + request.getImagen().length() + " caracteres.");
            System.out.println("=================================================");
            
            // --- ESPACIO PARA INTEGRACIÓN BIOMÉTRICA RECONOCIMIENTO ---
            // Aquí en un futuro se decodifica el Base64 y se compara con la foto base.
            boolean coincidenciaRostro = true; 
            // -----------------------------------------------------------

            if (coincidenciaRostro) {
                respuesta.put("exito", true);
                respuesta.put("mensaje", "Identidad biofacial verificada correctamente.");
                return ResponseEntity.ok(respuesta);
            } else {
                respuesta.put("exito", false);
                respuesta.put("mensaje", "El rostro capturado no coincide con los patrones registrados.");
                return ResponseEntity.ok(respuesta);
            }

        } catch (Exception e) {
            respuesta.put("exito", false);
            respuesta.put("mensaje", "Error interno al procesar la biometría: " + e.getMessage());
            return ResponseEntity.status(500).body(respuesta);
        }
    }
}