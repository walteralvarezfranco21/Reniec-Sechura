    package reniec.sechura.domain;

    import java.time.LocalDate;

    public class TramiteCompletoRequest {
        private Long idTipoTramite;
        private Long idOficina;
        private LocalDate fecha;
        private String hora;

        // Getters y Setters
        public Long getIdTipoTramite() { return idTipoTramite; }
        public void setIdTipoTramite(Long idTipoTramite) { this.idTipoTramite = idTipoTramite; }
        public Long getIdOficina() { return idOficina; }
        public void setIdOficina(Long idOficina) { this.idOficina = idOficina; }
        public LocalDate getFecha() { return fecha; }
        public void setFecha(LocalDate fecha) { this.fecha = fecha; }
        public String getHora() { return hora; }
        public void setHora(String hora) { this.hora = hora; }
    }