package cl.truckrental.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "informacion_sii")
public class InformacionSii {

    @Id
    @Column(name = "numrun_emp")
    private Long numrunEmp;

    @Column(name = "dvrun_emp", nullable = false, length = 1)
    private String dvrunEmp;

    @Column(name = "anno_tributario", nullable = false)
    private Integer annoTributario;

    @Column(name = "nombre_emp", nullable = false, length = 50)
    private String nombreEmp;

    @Column(name = "meses_trabajados_anno", nullable = false)
    private BigDecimal mesesTrabajadosAnno;

    @Column(name = "annos_trabajados", nullable = false)
    private Integer annosTrabajados;

    @Column(name = "sueldo_base_mensual", nullable = false)
    private Long sueldoBaseMensual;

    @Column(name = "sueldo_base_anual", nullable = false)
    private Long sueldoBaseAnual;

    @Column(name = "bono_por_annos_anual", nullable = false)
    private Long bonoPorAnnosAnual;

    @Column(name = "movilizacion_anual", nullable = false)
    private Long movilizacionAnual;

    @Column(name = "colacion_anual", nullable = false)
    private Long colacionAnual;

    @Column(name = "sueldo_bruto_anual", nullable = false)
    private Long sueldoBrutoAnual;

    @Column(name = "renta_imponible_anual", nullable = false)
    private Long rentaImponibleAnual;

    public Long getNumrunEmp() { return numrunEmp; }
    public void setNumrunEmp(Long numrunEmp) { this.numrunEmp = numrunEmp; }

    public String getDvrunEmp() { return dvrunEmp; }
    public void setDvrunEmp(String dvrunEmp) { this.dvrunEmp = dvrunEmp; }

    public Integer getAnnoTributario() { return annoTributario; }
    public void setAnnoTributario(Integer annoTributario) { this.annoTributario = annoTributario; }

    public String getNombreEmp() { return nombreEmp; }
    public void setNombreEmp(String nombreEmp) { this.nombreEmp = nombreEmp; }

    public BigDecimal getMesesTrabajadosAnno() { return mesesTrabajadosAnno; }
    public void setMesesTrabajadosAnno(BigDecimal mesesTrabajadosAnno) { this.mesesTrabajadosAnno = mesesTrabajadosAnno; }

    public Integer getAnnosTrabajados() { return annosTrabajados; }
    public void setAnnosTrabajados(Integer annosTrabajados) { this.annosTrabajados = annosTrabajados; }

    public Long getSueldoBaseMensual() { return sueldoBaseMensual; }
    public void setSueldoBaseMensual(Long sueldoBaseMensual) { this.sueldoBaseMensual = sueldoBaseMensual; }

    public Long getSueldoBaseAnual() { return sueldoBaseAnual; }
    public void setSueldoBaseAnual(Long sueldoBaseAnual) { this.sueldoBaseAnual = sueldoBaseAnual; }

    public Long getBonoPorAnnosAnual() { return bonoPorAnnosAnual; }
    public void setBonoPorAnnosAnual(Long bonoPorAnnosAnual) { this.bonoPorAnnosAnual = bonoPorAnnosAnual; }

    public Long getMovilizacionAnual() { return movilizacionAnual; }
    public void setMovilizacionAnual(Long movilizacionAnual) { this.movilizacionAnual = movilizacionAnual; }

    public Long getColacionAnual() { return colacionAnual; }
    public void setColacionAnual(Long colacionAnual) { this.colacionAnual = colacionAnual; }

    public Long getSueldoBrutoAnual() { return sueldoBrutoAnual; }
    public void setSueldoBrutoAnual(Long sueldoBrutoAnual) { this.sueldoBrutoAnual = sueldoBrutoAnual; }

    public Long getRentaImponibleAnual() { return rentaImponibleAnual; }
    public void setRentaImponibleAnual(Long rentaImponibleAnual) { this.rentaImponibleAnual = rentaImponibleAnual; }
}
