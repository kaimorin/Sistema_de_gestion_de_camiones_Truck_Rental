package cl.truckrental.api.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "empleado")
public class Empleado {

    @Id
    @Column(name = "numrun_emp")
    private Long numrunEmp;

    @Column(name = "dvrun_emp", nullable = false, length = 1)
    private String dvrunEmp;

    @Column(name = "appaterno_emp", nullable = false, length = 30)
    private String appaternoEmp;

    @Column(name = "apmaterno_emp", nullable = false, length = 30)
    private String apmaternoEmp;

    @Column(name = "pnombre_emp", nullable = false, length = 25)
    private String pnombreEmp;

    @Column(name = "snombre_emp", length = 25)
    private String snombreEmp;

    @Column(name = "direccion_emp", nullable = false, length = 60)
    private String direccionEmp;

    @Column(name = "sexo", nullable = false, length = 1)
    private String sexo;

    @Column(name = "celular_emp")
    private Long celularEmp;

    @Column(name = "fono_fijo_emp")
    private Long fonoFijoEmp;

    @Column(name = "fecha_nac", nullable = false)
    private LocalDate fechaNac;

    @Column(name = "fecha_contrato", nullable = false)
    private LocalDate fechaContrato;

    @Column(name = "sueldo_base", nullable = false)
    private Integer sueldoBase;

    @Column(name = "id_comuna")
    private Integer idComuna;

    @Column(name = "id_tipo_sal", nullable = false, length = 3)
    private String idTipoSal;

    @Column(name = "id_estado_civil", nullable = false)
    private Integer idEstadoCivil;

    @Column(name = "id_categoria_emp", nullable = false)
    private Integer idCategoriaEmp;

    public Long getNumrunEmp() { return numrunEmp; }
    public void setNumrunEmp(Long numrunEmp) { this.numrunEmp = numrunEmp; }

    public String getDvrunEmp() { return dvrunEmp; }
    public void setDvrunEmp(String dvrunEmp) { this.dvrunEmp = dvrunEmp; }

    public String getAppaternoEmp() { return appaternoEmp; }
    public void setAppaternoEmp(String appaternoEmp) { this.appaternoEmp = appaternoEmp; }

    public String getApmaternoEmp() { return apmaternoEmp; }
    public void setApmaternoEmp(String apmaternoEmp) { this.apmaternoEmp = apmaternoEmp; }

    public String getPnombreEmp() { return pnombreEmp; }
    public void setPnombreEmp(String pnombreEmp) { this.pnombreEmp = pnombreEmp; }

    public String getSnombreEmp() { return snombreEmp; }
    public void setSnombreEmp(String snombreEmp) { this.snombreEmp = snombreEmp; }

    public String getDireccionEmp() { return direccionEmp; }
    public void setDireccionEmp(String direccionEmp) { this.direccionEmp = direccionEmp; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public Long getCelularEmp() { return celularEmp; }
    public void setCelularEmp(Long celularEmp) { this.celularEmp = celularEmp; }

    public Long getFonoFijoEmp() { return fonoFijoEmp; }
    public void setFonoFijoEmp(Long fonoFijoEmp) { this.fonoFijoEmp = fonoFijoEmp; }

    public LocalDate getFechaNac() { return fechaNac; }
    public void setFechaNac(LocalDate fechaNac) { this.fechaNac = fechaNac; }

    public LocalDate getFechaContrato() { return fechaContrato; }
    public void setFechaContrato(LocalDate fechaContrato) { this.fechaContrato = fechaContrato; }

    public Integer getSueldoBase() { return sueldoBase; }
    public void setSueldoBase(Integer sueldoBase) { this.sueldoBase = sueldoBase; }

    public Integer getIdComuna() { return idComuna; }
    public void setIdComuna(Integer idComuna) { this.idComuna = idComuna; }

    public String getIdTipoSal() { return idTipoSal; }
    public void setIdTipoSal(String idTipoSal) { this.idTipoSal = idTipoSal; }

    public Integer getIdEstadoCivil() { return idEstadoCivil; }
    public void setIdEstadoCivil(Integer idEstadoCivil) { this.idEstadoCivil = idEstadoCivil; }

    public Integer getIdCategoriaEmp() { return idCategoriaEmp; }
    public void setIdCategoriaEmp(Integer idCategoriaEmp) { this.idCategoriaEmp = idCategoriaEmp; }
}
