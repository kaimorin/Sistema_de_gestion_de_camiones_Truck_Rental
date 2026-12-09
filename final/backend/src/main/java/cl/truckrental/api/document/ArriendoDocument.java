package cl.truckrental.api.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;

@Document(collection = "arriendos")
public class ArriendoDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    @Field("id_arriendo")
    private Integer idArriendo;

    @Field("fecha_ini_arriendo")
    private LocalDate fechaIniArriendo;

    @Field("dias_solicitados")
    private Integer diasSolicitados;

    @Field("fecha_devolucion")
    private LocalDate fechaDevolucion;

    private ClienteEmbedded cliente;

    private CamionEmbedded camion;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Integer getIdArriendo() { return idArriendo; }
    public void setIdArriendo(Integer idArriendo) { this.idArriendo = idArriendo; }

    public LocalDate getFechaIniArriendo() { return fechaIniArriendo; }
    public void setFechaIniArriendo(LocalDate fechaIniArriendo) { this.fechaIniArriendo = fechaIniArriendo; }

    public Integer getDiasSolicitados() { return diasSolicitados; }
    public void setDiasSolicitados(Integer diasSolicitados) { this.diasSolicitados = diasSolicitados; }

    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDate fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }

    public ClienteEmbedded getCliente() { return cliente; }
    public void setCliente(ClienteEmbedded cliente) { this.cliente = cliente; }

    public CamionEmbedded getCamion() { return camion; }
    public void setCamion(CamionEmbedded camion) { this.camion = camion; }
}
