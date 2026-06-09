package reniec.sechura.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reniec.sechura.domain.Cita;
import reniec.sechura.service.CitaService;

// Clase DTO para recibir los datos desde el frontend
class CitaRequest {
    public Integer idTramite;
    public Integer idHorario;
}

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @GetMapping("/horarios/{idOficina}")
    public ResponseEntity<?> listarHorarios(@PathVariable Integer idOficina) {
        return ResponseEntity.ok(citaService.listarHorariosDisponibles(idOficina));
    }

    // AQUI ESTA EL CAMBIO: Usamos @RequestBody y una clase DTO
    @PostMapping("/reservar")
    public ResponseEntity<?> reservarCita(@RequestBody CitaRequest request) {
        try {
            Cita cita = citaService.reservarCita(request.idTramite, request.idHorario);
            return ResponseEntity.ok(cita);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al procesar la cita: " + e.getMessage());
        }
    }
}