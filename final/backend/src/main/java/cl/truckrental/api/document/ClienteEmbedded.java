package cl.truckrental.api.document;

import org.springframework.data.mongodb.core.mapping.Field;

public class ClienteEmbedded {

    @Field("numrun_cli")
    private Long numrunCli;

    private String nombre;

    @Field("id_comuna")
    private Integer idComuna;

    public ClienteEmbedded() {
    }

    public ClienteEmbedded(Long numrunCli, String nombre, Integer idComuna) {
        this.numrunCli = numrunCli;
        this.nombre = nombre;
        this.idComuna = idComuna;
    }

    public Long getNumrunCli() { return numrunCli; }
    public void setNumrunCli(Long numrunCli) { this.numrunCli = numrunCli; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getIdComuna() { return idComuna; }
    public void setIdComuna(Integer idComuna) { this.idComuna = idComuna; }
}
