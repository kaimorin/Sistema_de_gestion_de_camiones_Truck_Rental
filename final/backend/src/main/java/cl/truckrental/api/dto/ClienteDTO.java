package cl.truckrental.api.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class ClienteDTO {

    @NotNull(message = "El RUN es obligatorio")
    @Positive(message = "El RUN debe ser positivo")
    private Long numrunCli;

    @NotBlank(message = "El dígito verificador es obligatorio")
    @Size(max = 1, message = "El dígito verificador debe tener 1 carácter")
    private String dvrunCli;

    @NotBlank(message = "El apellido paterno es obligatorio")
    @Size(max = 30)
    private String appaternoCli;

    @NotBlank(message = "El apellido materno es obligatorio")
    @Size(max = 30)
    private String apmaternoCli;

    @NotBlank(message = "El primer nombre es obligatorio")
    @Size(max = 30)
    private String pnombreCli;

    @Size(max = 30)
    private String snombreCli;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 60)
    private String direccion;

    private Long celularCli;

    private Long fonoFijoCli;

    @NotNull(message = "La renta es obligatoria")
    @Min(value = 0, message = "La renta no puede ser negativa")
    private Integer renta;

    private LocalDate fechaNacCli;

    private Integer idComuna;

    @NotNull(message = "La categoría de cliente es obligatoria")
    private Integer idCategoriaCli;

    @NotNull(message = "El estado civil es obligatorio")
    private Integer idEstadoCivil;

    public Long getNumrunCli() { return numrunCli; }
    public void setNumrunCli(Long numrunCli) { this.numrunCli = numrunCli; }

    public String getDvrunCli() { return dvrunCli; }
    public void setDvrunCli(String dvrunCli) { this.dvrunCli = dvrunCli; }

    public String getAppaternoCli() { return appaternoCli; }
    public void setAppaternoCli(String appaternoCli) { this.appaternoCli = appaternoCli; }

    public String getApmaternoCli() { return apmaternoCli; }
    public void setApmaternoCli(String apmaternoCli) { this.apmaternoCli = apmaternoCli; }

    public String getPnombreCli() { return pnombreCli; }
    public void setPnombreCli(String pnombreCli) { this.pnombreCli = pnombreCli; }

    public String getSnombreCli() { return snombreCli; }
    public void setSnombreCli(String snombreCli) { this.snombreCli = snombreCli; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public Long getCelularCli() { return celularCli; }
    public void setCelularCli(Long celularCli) { this.celularCli = celularCli; }

    public Long getFonoFijoCli() { return fonoFijoCli; }
    public void setFonoFijoCli(Long fonoFijoCli) { this.fonoFijoCli = fonoFijoCli; }

    public Integer getRenta() { return renta; }
    public void setRenta(Integer renta) { this.renta = renta; }

    public LocalDate getFechaNacCli() { return fechaNacCli; }
    public void setFechaNacCli(LocalDate fechaNacCli) { this.fechaNacCli = fechaNacCli; }

    public Integer getIdComuna() { return idComuna; }
    public void setIdComuna(Integer idComuna) { this.idComuna = idComuna; }

    public Integer getIdCategoriaCli() { return idCategoriaCli; }
    public void setIdCategoriaCli(Integer idCategoriaCli) { this.idCategoriaCli = idCategoriaCli; }

    public Integer getIdEstadoCivil() { return idEstadoCivil; }
    public void setIdEstadoCivil(Integer idEstadoCivil) { this.idEstadoCivil = idEstadoCivil; }
}
