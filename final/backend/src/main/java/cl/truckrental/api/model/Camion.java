package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "camion")
public class Camion {

    @Id
    @Column(name = "nro_patente", length = 6)
    private String nroPatente;

    @Column(name = "color", nullable = false, length = 15)
    private String color;

    @Column(name = "motor", nullable = false, length = 5)
    private String motor;

    @Column(name = "anio")
    private Integer anio;

    @Column(name = "valor_arriendo_dia", nullable = false)
    private Integer valorArriendoDia;

    @Column(name = "valor_garantia_dia")
    private Integer valorGarantiaDia;

    @Column(name = "id_tipo_camion", nullable = false, length = 1)
    private String idTipoCamion;

    @Column(name = "numrun_emp")
    private Long numrunEmp;

    @Column(name = "id_marca", nullable = false)
    private Integer idMarca;

    public String getNroPatente() { return nroPatente; }
    public void setNroPatente(String nroPatente) { this.nroPatente = nroPatente; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getMotor() { return motor; }
    public void setMotor(String motor) { this.motor = motor; }

    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }

    public Integer getValorArriendoDia() { return valorArriendoDia; }
    public void setValorArriendoDia(Integer valorArriendoDia) { this.valorArriendoDia = valorArriendoDia; }

    public Integer getValorGarantiaDia() { return valorGarantiaDia; }
    public void setValorGarantiaDia(Integer valorGarantiaDia) { this.valorGarantiaDia = valorGarantiaDia; }

    public String getIdTipoCamion() { return idTipoCamion; }
    public void setIdTipoCamion(String idTipoCamion) { this.idTipoCamion = idTipoCamion; }

    public Long getNumrunEmp() { return numrunEmp; }
    public void setNumrunEmp(Long numrunEmp) { this.numrunEmp = numrunEmp; }

    public Integer getIdMarca() { return idMarca; }
    public void setIdMarca(Integer idMarca) { this.idMarca = idMarca; }
}
