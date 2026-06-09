package reniec.sechura.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import reniec.sechura.domain.Ciudadano;
import java.util.Optional;

@Repository
public interface CiudadanoRepository extends JpaRepository<Ciudadano, Long> {
    
    // Esta es la propiedad correcta según tu mapeo estructurado (datosPersonales -> dni)
    Optional<Ciudadano> findByDatosPersonalesDni(String dni);
}