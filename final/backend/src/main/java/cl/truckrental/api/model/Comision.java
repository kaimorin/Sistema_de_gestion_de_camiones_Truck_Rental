package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "comision")
public class Comision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comision")
    private Integer idComision;

    @Column(name = "dia_ini_arriendo", nullable = false)
    private Integer diaIniArriendo;

    @Column(name = "dia_fin_arriendo", nullable = false)
    private Integer diaFinArriendo;

    @Column(name = "porc_comision", nullable = false)
    private Integer porcComision;

    public Integer getIdComision() { return idComision; }
    public void setIdComision(Integer idComision) { this.idComision = idComision; }

    public Integer getDiaIniArriendo() { return diaIniArriendo; }
    public void setDiaIniArriendo(Integer diaIniArriendo) { this.diaIniArriendo = diaIniArriendo; }

    public Integer getDiaFinArriendo() { return diaFinArriendo; }
    public void setDiaFinArriendo(Integer diaFinArriendo) { this.diaFinArriendo = diaFinArriendo; }

    public Integer getPorcComision() { return porcComision; }
    public void setPorcComision(Integer porcComision) { this.porcComision = porcComision; }
}
