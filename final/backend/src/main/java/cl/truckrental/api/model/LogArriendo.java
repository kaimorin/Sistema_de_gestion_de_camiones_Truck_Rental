package cl.truckrental.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "log_arriendo")
public class LogArriendo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_log")
    private Long idLog;

    @Column(name = "nivel", nullable = false, length = 10)
    private String nivel;

    @Column(name = "operacion", nullable = false, length = 10)
    private String operacion;

    @Column(name = "id_arriendo")
    private Integer idArriendo;

    @Column(name = "fecha", insertable = false, updatable = false)
    private LocalDateTime fecha;

    public Long getIdLog() { return idLog; }
    public void setIdLog(Long idLog) { this.idLog = idLog; }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }

    public String getOperacion() { return operacion; }
    public void setOperacion(String operacion) { this.operacion = operacion; }

    public Integer getIdArriendo() { return idArriendo; }
    public void setIdArriendo(Integer idArriendo) { this.idArriendo = idArriendo; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}
