package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tipo_camion")
public class TipoCamion {

    @Id
    @Column(name = "id_tipo_camion", length = 1)
    private String idTipoCamion;

    @Column(name = "nombre_tipo_camion", nullable = false, length = 40)
    private String nombreTipoCamion;

    public String getIdTipoCamion() { return idTipoCamion; }
    public void setIdTipoCamion(String idTipoCamion) { this.idTipoCamion = idTipoCamion; }

    public String getNombreTipoCamion() { return nombreTipoCamion; }
    public void setNombreTipoCamion(String nombreTipoCamion) { this.nombreTipoCamion = nombreTipoCamion; }
}
