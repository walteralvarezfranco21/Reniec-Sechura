package reniec.sechura.domain;

public class ValidacionFacialRequest {
    private String dni;
    private String imagen; // Recibe la cadena Base64 que genera la webcam

    // Getters y Setters
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
}