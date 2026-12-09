package cl.truckrental.api.dto;

public class HistorialArriendoDTO {

    private Integer annoProceso;
    private String nroPatente;
    private Integer valorArriendoDia;
    private Integer valorGarantiaDia;
    private Long totalVecesArrendado;

    public HistorialArriendoDTO() {
    }

    public HistorialArriendoDTO(Integer annoProceso, String nroPatente, Integer valorArriendoDia,
                                Integer valorGarantiaDia, Long totalVecesArrendado) {
        this.annoProceso = annoProceso;
        this.nroPatente = nroPatente;
        this.valorArriendoDia = valorArriendoDia;
        this.valorGarantiaDia = valorGarantiaDia;
        this.totalVecesArrendado = totalVecesArrendado;
    }

    public Integer getAnnoProceso() { return annoProceso; }
    public void setAnnoProceso(Integer annoProceso) { this.annoProceso = annoProceso; }

    public String getNroPatente() { return nroPatente; }
    public void setNroPatente(String nroPatente) { this.nroPatente = nroPatente; }

    public Integer getValorArriendoDia() { return valorArriendoDia; }
    public void setValorArriendoDia(Integer valorArriendoDia) { this.valorArriendoDia = valorArriendoDia; }

    public Integer getValorGarantiaDia() { return valorGarantiaDia; }
    public void setValorGarantiaDia(Integer valorGarantiaDia) { this.valorGarantiaDia = valorGarantiaDia; }

    public Long getTotalVecesArrendado() { return totalVecesArrendado; }
    public void setTotalVecesArrendado(Long totalVecesArrendado) { this.totalVecesArrendado = totalVecesArrendado; }
}
