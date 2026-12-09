package cl.truckrental.api.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @Column(name = "numrun_cli")
    private Long numrunCli;

    @Column(name = "dvrun_cli", nullable = false, length = 1)
    private String dvrunCli;

    @Column(name = "appaterno_cli", nullable = false, length = 30)
    private String appaternoCli;

    @Column(name = "apmaterno_cli", nullable = false, length = 30)
    private String apmaternoCli;

    @Column(name = "pnombre_cli", nullable = false, length = 30)
    private String pnombreCli;

    @Column(name = "snombre_cli", length = 30)
    private String snombreCli;

    @Column(name = "direccion", nullable = false, length = 60)
    private String direccion;

    @Column(name = "celular_cli")
    private Long celularCli;

    @Column(name = "fono_fijo_cli")
    private Long fonoFijoCli;

    @Column(name = "renta", nullable = false)
    private Integer renta;

    @Column(name = "fecha_nac_cli")
    private LocalDate fechaNacCli;

    @Column(name = "id_comuna")
    private Integer idComuna;

    @Column(name = "id_categoria_cli", nullable = false)
    private Integer idCategoriaCli;

    @Column(name = "id_estado_civil", nullable = false)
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
