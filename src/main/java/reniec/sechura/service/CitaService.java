package reniec.sechura.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reniec.sechura.domain.Cita;
import reniec.sechura.domain.Horario;
import reniec.sechura.domain.Tramite;
import reniec.sechura.repository.CitaRepository;
import reniec.sechura.repository.HorarioRepository;
import reniec.sechura.repository.TramiteRepository;

import java.util.List;
import java.util.UUID;

@Service
public class CitaService {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private TramiteRepository tramiteRepository;

    public List<Horario> listarHorariosDisponibles(Integer idOficina) {
        return horarioRepository.findByOficinaIdOficinaAndDisponibleTrue(idOficina);
    }

    public Cita reservarCita(Integer idTramite, Integer idHorario) {
        Tramite tramite = tramiteRepository.findById(idTramite)
                .orElseThrow(() -> new RuntimeException("Trámite no encontrado"));
        
        Horario horario = horarioRepository.findById(idHorario)
                .orElseThrow(() -> new RuntimeException("Horario no encontrado"));

        if (!horario.getDisponible() || horario.getCitasActuales() >= horario.getCapacidadMax()) {
            throw new RuntimeException("Horario sin capacidad disponible");
        }

        // Check if Tramite already has a Cita
        if (citaRepository.findByTramiteIdTramite(idTramite).isPresent()) {
            throw new RuntimeException("El trámite ya tiene una cita asignada");
        }

        horario.setCitasActuales(horario.getCitasActuales() + 1);
        if (horario.getCitasActuales() >= horario.getCapacidadMax()) {
            horario.setDisponible(false);
        }
        horarioRepository.save(horario);

        Cita cita = new Cita();
        cita.setTramite(tramite);
        cita.setHorario(horario);
        cita.setEstadoCita(Cita.EstadoCita.RESERVADA);
        cita.setTicketDigital("QR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        
        return citaRepository.save(cita);
    }
}
