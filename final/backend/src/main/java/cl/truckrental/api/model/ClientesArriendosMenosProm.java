package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "clientes_arriendos_menos_prom")
public class ClientesArriendosMenosProm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "correlativo")
    private Long correlativo;

    @Column(name = "anno_proceso", nullable = false)
    private Integer annoProceso;

    @Column(name = "nombre_cliente", nullable = false, length = 50)
    private String nombreCliente;

    @Column(name = "total_arriendos", nullable = false)
    private Integer totalArriendos;

    public Long getCorrelativo() { return correlativo; }
    public void setCorrelativo(Long correlativo) { this.correlativo = correlativo; }

    public Integer getAnnoProceso() { return annoProceso; }
    public void setAnnoProceso(Integer annoProceso) { this.annoProceso = annoProceso; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public Integer getTotalArriendos() { return totalArriendos; }
    public void setTotalArriendos(Integer totalArriendos) { this.totalArriendos = totalArriendos; }
}
