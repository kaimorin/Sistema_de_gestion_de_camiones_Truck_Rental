package cl.truckrental.api.dto;

public class DetalleArriendoDTO {

    private Integer idArriendo;
    private Integer diasSolicitados;
    private Integer comision;

    public DetalleArriendoDTO() {
    }

    public DetalleArriendoDTO(Integer idArriendo, Integer diasSolicitados, Integer comision) {
        this.idArriendo = idArriendo;
        this.diasSolicitados = diasSolicitados;
        this.comision = comision;
    }

    public Integer getIdArriendo() { return idArriendo; }
    public void setIdArriendo(Integer idArriendo) { this.idArriendo = idArriendo; }

    public Integer getDiasSolicitados() { return diasSolicitados; }
    public void setDiasSolicitados(Integer diasSolicitados) { this.diasSolicitados = diasSolicitados; }

    public Integer getComision() { return comision; }
    public void setComision(Integer comision) { this.comision = comision; }
}
