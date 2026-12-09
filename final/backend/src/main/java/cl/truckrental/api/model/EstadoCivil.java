package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "estado_civil")
public class EstadoCivil {

    @Id
    @Column(name = "id_estado_civil")
    private Integer idEstadoCivil;

    @Column(name = "nombre_estado_civil", nullable = false, length = 25)
    private String nombreEstadoCivil;

    public Integer getIdEstadoCivil() { return idEstadoCivil; }
    public void setIdEstadoCivil(Integer idEstadoCivil) { this.idEstadoCivil = idEstadoCivil; }

    public String getNombreEstadoCivil() { return nombreEstadoCivil; }
    public void setNombreEstadoCivil(String nombreEstadoCivil) { this.nombreEstadoCivil = nombreEstadoCivil; }
}
