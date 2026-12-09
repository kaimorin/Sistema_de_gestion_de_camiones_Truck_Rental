package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "bonif_arriendos_mensual")
@IdClass(BonifArriendosMensualId.class)
public class BonifArriendosMensual {

    @Id
    @Column(name = "anno_mes")
    private Integer annoMes;

    @Id
    @Column(name = "numrun_emp")
    private Long numrunEmp;

    @Column(name = "nombre_empleado", nullable = false, length = 50)
    private String nombreEmpleado;

    @Column(name = "sueldo_base", nullable = false)
    private Integer sueldoBase;

    @Column(name = "total_arriendos_mensual", nullable = false)
    private Integer totalArriendosMensual;

    @Column(name = "bonif_por_arriendos", nullable = false)
    private Integer bonifPorArriendos;

    public Integer getAnnoMes() { return annoMes; }
    public void setAnnoMes(Integer annoMes) { this.annoMes = annoMes; }

    public Long getNumrunEmp() { return numrunEmp; }
    public void setNumrunEmp(Long numrunEmp) { this.numrunEmp = numrunEmp; }

    public String getNombreEmpleado() { return nombreEmpleado; }
    public void setNombreEmpleado(String nombreEmpleado) { this.nombreEmpleado = nombreEmpleado; }

    public Integer getSueldoBase() { return sueldoBase; }
    public void setSueldoBase(Integer sueldoBase) { this.sueldoBase = sueldoBase; }

    public Integer getTotalArriendosMensual() { return totalArriendosMensual; }
    public void setTotalArriendosMensual(Integer totalArriendosMensual) { this.totalArriendosMensual = totalArriendosMensual; }

    public Integer getBonifPorArriendos() { return bonifPorArriendos; }
    public void setBonifPorArriendos(Integer bonifPorArriendos) { this.bonifPorArriendos = bonifPorArriendos; }
}
