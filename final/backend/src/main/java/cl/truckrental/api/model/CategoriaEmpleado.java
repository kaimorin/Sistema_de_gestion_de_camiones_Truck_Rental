package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categoria_empleado")
public class CategoriaEmpleado {

    @Id
    @Column(name = "id_categoria_emp")
    private Integer idCategoriaEmp;

    @Column(name = "desc_categoria_emp", nullable = false, length = 30)
    private String descCategoriaEmp;

    public Integer getIdCategoriaEmp() { return idCategoriaEmp; }
    public void setIdCategoriaEmp(Integer idCategoriaEmp) { this.idCategoriaEmp = idCategoriaEmp; }

    public String getDescCategoriaEmp() { return descCategoriaEmp; }
    public void setDescCategoriaEmp(String descCategoriaEmp) { this.descCategoriaEmp = descCategoriaEmp; }
}
