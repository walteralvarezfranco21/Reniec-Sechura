package reniec.sechura.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import reniec.sechura.domain.Ciudadano;
import reniec.sechura.domain.Persona;
import reniec.sechura.repository.CiudadanoRepository;

import java.util.Map;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private CiudadanoRepository ciudadanoRepository;

    private final String API_TOKEN = "cGVydWRldnMucHJvZHVjdGlvbi5maXRjb2RlcnMuNmExMjkxOTExYzlhY2M1YmI0MjI2Yjg1";
    private final String API_URL = "https://api.perudevs.com/api/v1/dni/simple";

    @SuppressWarnings("unchecked")
    public Ciudadano autenticarPorDni(String dni) {
        // 1. Consultar si ya existe en nuestra BD local
        Optional<Ciudadano> ciudadanoOpt = ciudadanoRepository.findByDatosPersonalesDni(dni);
        if (ciudadanoOpt.isPresent()) {
            return ciudadanoOpt.get();
        }

        // 2. Si no existe, validar con la API externa de PeruDevs
        RestTemplate restTemplate = new RestTemplate();
        String url = API_URL + "?document=" + dni + "&key=" + API_TOKEN;

        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                
                // Extraer el resultado (la API de PeruDevs suele devolver un objeto "resultado")
                Map<String, String> data = (Map<String, String>) body.get("resultado");

                if (data != null && data.containsKey("nombres")) {
                    // 3. Crear y registrar automáticamente al nuevo ciudadano
                    Persona persona = new Persona();
                    persona.setDni(dni);
                    persona.setNombres(data.getOrDefault("nombres", ""));
                    
                    String apPaterno = data.getOrDefault("apellido_paterno", "");
                    String apMaterno = data.getOrDefault("apellido_materno", "");
                    persona.setApellidos(apPaterno + " " + apMaterno);

                    Ciudadano nuevoCiudadano = new Ciudadano();
                    nuevoCiudadano.setUsername(dni);
                    nuevoCiudadano.setPasswordHash("AUTO_LOGIN"); // Opcional: manejar con seguridad real después
                    nuevoCiudadano.setRol("CIUDADANO");
                    nuevoCiudadano.setDatosPersonales(persona);

                    // Guardar en base de datos local para la próxima vez
                    return ciudadanoRepository.save(nuevoCiudadano);
                }
            }
        } catch (Exception e) {
            // Loguear error técnico
            System.err.println("Error al consumir API externa: " + e.getMessage());
            throw new RuntimeException("No se pudo establecer conexión con el servicio de validación de RENIEC.");
        }

        throw new RuntimeException("El DNI ingresado no es válido o no existe en los registros.");
    }
}