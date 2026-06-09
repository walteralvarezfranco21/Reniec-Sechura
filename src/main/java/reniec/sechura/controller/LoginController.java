package reniec.sechura.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import reniec.sechura.domain.Ciudadano;

@Controller
public class LoginController {

    // 1. Redirección raíz a login
    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    // 2. Muestra la pantalla de login
    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    // 3. Muestra panel de trámites con el nombre del usuario logueado
    @GetMapping("/tramites")
    public String mostrarPanelTramites(HttpSession session, Model model) {
        // Recuperamos el objeto guardado en el AuthController
        Ciudadano ciudadano = (Ciudadano) session.getAttribute("ciudadanoLogueado");
        
        // Seguridad: Si no hay nadie logueado, regresamos al login
        if (ciudadano == null) {
            return "redirect:/login";
        }
        
        // Preparamos el nombre completo para mostrarlo en el HTML
        String nombreCompleto = ciudadano.getDatosPersonales().getNombres() + " " + 
                               ciudadano.getDatosPersonales().getApellidos();
        
        // Enviamos el dato a la vista "tramites.html"
        model.addAttribute("nombreCiudadano", nombreCompleto);
        
        return "tramites";
    }
}