package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "hist_arriendo_anual_camion")
@IdClass(HistArriendoAnualId.class)
public class HistArriendoAnualCamion {

    @Id
    @Column(name = "anno_proceso")
    private Integer annoProceso;

    @Id
    @Column(name = "nro_patente", length = 6)
    private String nroPatente;

    @Column(name = "valor_arriendo_dia", nullable = false)
    private Integer valorArriendoDia;

    @Column(name = "valor_garactia_dia")
    private Integer valorGaractiaDia;

    @Column(name = "total_veces_arrendado", nullable = false)
    private Integer totalVecesArrendado;

    public Integer getAnnoProceso() { return annoProceso; }
    public void setAnnoProceso(Integer annoProceso) { this.annoProceso = annoProceso; }

    public String getNroPatente() { return nroPatente; }
    public void setNroPatente(String nroPatente) { this.nroPatente = nroPatente; }

    public Integer getValorArriendoDia() { return valorArriendoDia; }
    public void setValorArriendoDia(Integer valorArriendoDia) { this.valorArriendoDia = valorArriendoDia; }

    public Integer getValorGaractiaDia() { return valorGaractiaDia; }
    public void setValorGaractiaDia(Integer valorGaractiaDia) { this.valorGaractiaDia = valorGaractiaDia; }

    public Integer getTotalVecesArrendado() { return totalVecesArrendado; }
    public void setTotalVecesArrendado(Integer totalVecesArrendado) { this.totalVecesArrendado = totalVecesArrendado; }
}
