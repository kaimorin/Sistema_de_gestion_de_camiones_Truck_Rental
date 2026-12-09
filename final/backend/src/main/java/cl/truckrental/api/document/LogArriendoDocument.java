package cl.truckrental.api.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@Document(collection = "log_arriendo")
public class LogArriendoDocument {

    @Id
    private String id;

    private String nivel;

    private String operacion;

    @Field("id_arriendo")
    private Integer idArriendo;

    private Instant fecha;

    private String usuario;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }

    public String getOperacion() { return operacion; }
    public void setOperacion(String operacion) { this.operacion = operacion; }

    public Integer getIdArriendo() { return idArriendo; }
    public void setIdArriendo(Integer idArriendo) { this.idArriendo = idArriendo; }

    public Instant getFecha() { return fecha; }
    public void setFecha(Instant fecha) { this.fecha = fecha; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
}
