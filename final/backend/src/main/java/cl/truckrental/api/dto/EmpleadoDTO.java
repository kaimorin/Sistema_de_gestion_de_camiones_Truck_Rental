package cl.truckrental.api.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class EmpleadoDTO {

    @NotNull(message = "El RUN es obligatorio")
    @Positive(message = "El RUN debe ser positivo")
    private Long numrunEmp;

    @NotBlank(message = "El dígito verificador es obligatorio")
    @Size(max = 1)
    private String dvrunEmp;

    @NotBlank(message = "El apellido paterno es obligatorio")
    @Size(max = 30)
    private String appaternoEmp;

    @NotBlank(message = "El apellido materno es obligatorio")
    @Size(max = 30)
    private String apmaternoEmp;

    @NotBlank(message = "El primer nombre es obligatorio")
    @Size(max = 25)
    private String pnombreEmp;

    @Size(max = 25)
    private String snombreEmp;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 60)
    private String direccionEmp;

    @NotBlank(message = "El sexo es obligatorio")
    @Pattern(regexp = "[FM]", message = "El sexo debe ser F o M")
    private String sexo;

    private Long celularEmp;

    private Long fonoFijoEmp;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    private LocalDate fechaNac;

    @NotNull(message = "La fecha de contrato es obligatoria")
    private LocalDate fechaContrato;

    @NotNull(message = "El sueldo base es obligatorio")
    @Min(value = 0, message = "El sueldo base no puede ser negativo")
    private Integer sueldoBase;

    private Integer idComuna;

    @NotBlank(message = "El tipo de salud es obligatorio")
    @Size(max = 3)
    private String idTipoSal;

    @NotNull(message = "El estado civil es obligatorio")
    private Integer idEstadoCivil;

    @NotNull(message = "La categoría de empleado es obligatoria")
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
