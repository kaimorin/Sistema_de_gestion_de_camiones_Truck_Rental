package cl.truckrental.api.document;

import org.springframework.data.mongodb.core.mapping.Field;

public class CamionEmbedded {

    @Field("nro_patente")
    private String nroPatente;

    private String marca;

    private String tipo;

    @Field("valor_arriendo_dia")
    private Integer valorArriendoDia;

    public CamionEmbedded() {
    }

    public CamionEmbedded(String nroPatente, String marca, String tipo, Integer valorArriendoDia) {
        this.nroPatente = nroPatente;
        this.marca = marca;
        this.tipo = tipo;
        this.valorArriendoDia = valorArriendoDia;
    }

    public String getNroPatente() { return nroPatente; }
    public void setNroPatente(String nroPatente) { this.nroPatente = nroPatente; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Integer getValorArriendoDia() { return valorArriendoDia; }
    public void setValorArriendoDia(Integer valorArriendoDia) { this.valorArriendoDia = valorArriendoDia; }
}
