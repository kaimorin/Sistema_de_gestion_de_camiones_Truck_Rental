package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categoria_cliente")
public class CategoriaCliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria_cli")
    private Integer idCategoriaCli;

    @Column(name = "nombre_categoria_cli", nullable = false, length = 20)
    private String nombreCategoriaCli;

    public Integer getIdCategoriaCli() { return idCategoriaCli; }
    public void setIdCategoriaCli(Integer idCategoriaCli) { this.idCategoriaCli = idCategoriaCli; }

    public String getNombreCategoriaCli() { return nombreCategoriaCli; }
    public void setNombreCategoriaCli(String nombreCategoriaCli) { this.nombreCategoriaCli = nombreCategoriaCli; }
}
