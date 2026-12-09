package cl.truckrental.api.dto;

public class CalculoArriendoDTO {

    private String nroPatente;
    private Integer diasSolicitados;
    private Integer valorArriendoDia;
    private Integer valorArriendo;
    private Integer porcComision;
    private Integer comision;
    private Integer valorTotalConComision;

    public CalculoArriendoDTO() {
    }

    public CalculoArriendoDTO(String nroPatente, Integer diasSolicitados, Integer valorArriendoDia,
                              Integer valorArriendo, Integer porcComision, Integer comision,
                              Integer valorTotalConComision) {
        this.nroPatente = nroPatente;
        this.diasSolicitados = diasSolicitados;
        this.valorArriendoDia = valorArriendoDia;
        this.valorArriendo = valorArriendo;
        this.porcComision = porcComision;
        this.comision = comision;
        this.valorTotalConComision = valorTotalConComision;
    }

    public String getNroPatente() { return nroPatente; }
    public void setNroPatente(String nroPatente) { this.nroPatente = nroPatente; }

    public Integer getDiasSolicitados() { return diasSolicitados; }
    public void setDiasSolicitados(Integer diasSolicitados) { this.diasSolicitados = diasSolicitados; }

    public Integer getValorArriendoDia() { return valorArriendoDia; }
    public void setValorArriendoDia(Integer valorArriendoDia) { this.valorArriendoDia = valorArriendoDia; }

    public Integer getValorArriendo() { return valorArriendo; }
    public void setValorArriendo(Integer valorArriendo) { this.valorArriendo = valorArriendo; }

    public Integer getPorcComision() { return porcComision; }
    public void setPorcComision(Integer porcComision) { this.porcComision = porcComision; }

    public Integer getComision() { return comision; }
    public void setComision(Integer comision) { this.comision = comision; }

    public Integer getValorTotalConComision() { return valorTotalConComision; }
    public void setValorTotalConComision(Integer valorTotalConComision) { this.valorTotalConComision = valorTotalConComision; }
}
