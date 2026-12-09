package cl.truckrental.api.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "arriendo_camion")
public class ArriendoCamion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_arriendo")
    private Integer idArriendo;

    @Column(name = "nro_patente", nullable = false, length = 6)
    private String nroPatente;

    @Column(name = "numrun_cli", nullable = false)
    private Long numrunCli;

    @Column(name = "fecha_ini_arriendo", nullable = false)
    private LocalDate fechaIniArriendo;

    @Column(name = "dias_solicitados")
    private Integer diasSolicitados;

    @Column(name = "fecha_devolucion")
    private LocalDate fechaDevolucion;

    public Integer getIdArriendo() { return idArriendo; }
    public void setIdArriendo(Integer idArriendo) { this.idArriendo = idArriendo; }

    public String getNroPatente() { return nroPatente; }
    public void setNroPatente(String nroPatente) { this.nroPatente = nroPatente; }

    public Long getNumrunCli() { return numrunCli; }
    public void setNumrunCli(Long numrunCli) { this.numrunCli = numrunCli; }

    public LocalDate getFechaIniArriendo() { return fechaIniArriendo; }
    public void setFechaIniArriendo(LocalDate fechaIniArriendo) { this.fechaIniArriendo = fechaIniArriendo; }

    public Integer getDiasSolicitados() { return diasSolicitados; }
    public void setDiasSolicitados(Integer diasSolicitados) { this.diasSolicitados = diasSolicitados; }

    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDate fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
}
