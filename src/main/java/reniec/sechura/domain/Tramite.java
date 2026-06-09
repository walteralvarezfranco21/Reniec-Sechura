package reniec.sechura.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "tramite") // Se mapea a la tabla de MySQL
public class Tramite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTramite;

    @ManyToOne
    @JoinColumn(name = "idCiudadano", nullable = false)
    private Ciudadano ciudadano;

    @ManyToOne
    @JoinColumn(name = "idTipoTramite", nullable = false)
    private TipoTramite tipoTramite;

    @Column(unique = true, nullable = false)
    private String codigoTramite;

    private LocalDate fechaSolicitud;
    private LocalDate fechaEntregaEst;

    @Enumerated(EnumType.STRING)
    private EstadoTramite estado = EstadoTramite.PENDIENTE;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @PrePersist
    protected void onCreate() {
        this.fechaSolicitud = LocalDate.now();
    }

    // --- GETTERS AND SETTERS ---

    public Integer getIdTramite() { return idTramite; }
    public void setIdTramite(Integer idTramite) { this.idTramite = idTramite; }

    public Ciudadano getCiudadano() { return ciudadano; }
    public void setCiudadano(Ciudadano ciudadano) { this.ciudadano = ciudadano; }

    public TipoTramite getTipoTramite() { return tipoTramite; }
    public void setTipoTramite(TipoTramite tipoTramite) { this.tipoTramite = tipoTramite; }

    public String getCodigoTramite() { return codigoTramite; }
    public void setCodigoTramite(String codigoTramite) { this.codigoTramite = codigoTramite; }

    public LocalDate getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDate fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public LocalDate getFechaEntregaEst() { return fechaEntregaEst; }
    public void setFechaEntregaEst(LocalDate fechaEntregaEst) { this.fechaEntregaEst = fechaEntregaEst; }

    public EstadoTramite getEstado() { return estado; }
    public void setEstado(EstadoTramite estado) { this.estado = estado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}