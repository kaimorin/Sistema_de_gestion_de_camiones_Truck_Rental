package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tipo_salud")
public class TipoSalud {

    @Id
    @Column(name = "id_tipo_sal", length = 3)
    private String idTipoSal;

    @Column(name = "descripcion", nullable = false, length = 100)
    private String descripcion;

    @Column(name = "pct_sueldo", nullable = false)
    private Double pctSueldo;

    public String getIdTipoSal() { return idTipoSal; }
    public void setIdTipoSal(String idTipoSal) { this.idTipoSal = idTipoSal; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Double getPctSueldo() { return pctSueldo; }
    public void setPctSueldo(Double pctSueldo) { this.pctSueldo = pctSueldo; }
}
