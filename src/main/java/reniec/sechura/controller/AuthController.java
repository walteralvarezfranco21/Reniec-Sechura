package reniec.sechura.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reniec.sechura.domain.Ciudadano;
import reniec.sechura.service.UsuarioService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    // Se añadió @ResponseBody explícito para asegurar el formato JSON
    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> loginDni(@RequestParam("dni") String dni, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 1. Autenticar
            Ciudadano ciudadano = usuarioService.autenticarPorDni(dni);
            
            if (ciudadano == null) {
                throw new Exception("Ciudadano no encontrado");
            }

            // 2. Guardar en sesión
            session.setAttribute("ciudadanoLogueado", ciudadano);
            
            // 3. Respuesta exitosa
            response.put("status", "success");
            response.put("datosPersonales", ciudadano.getDatosPersonales());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            // 4. Respuesta de error
            response.put("status", "error");
            response.put("message", e.getMessage());
            // Es mejor devolver 404 o 401 (Unauthorized)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}