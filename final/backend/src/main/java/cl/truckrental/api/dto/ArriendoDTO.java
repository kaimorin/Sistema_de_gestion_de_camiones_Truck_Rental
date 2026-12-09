package cl.truckrental.api.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class ArriendoDTO {

    @NotBlank(message = "La patente es obligatoria")
    @Size(max = 6)
    private String nroPatente;

    @NotNull(message = "El RUN del cliente es obligatorio")
    private Long numrunCli;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaIniArriendo;

    @NotNull(message = "Los días solicitados son obligatorios")
    @Min(value = 1, message = "Los días solicitados deben ser mayores a 0")
    private Integer diasSolicitados;

    private LocalDate fechaDevolucion;

    public String getNroPatente() { return nroPatente; }
    public void setNroPatente(String nroPatente) { this.nroPatente = nroPatente; }

    public Long getNumrunCli() { return numrunCli; }
    public void setNumrunCli(Long numrunCli) { this.numrunCli = numrunCli; }

    public LocalDate getFechaIniArriendo() { return fechaIniArriendo; }
    public void setFechaIniArriendo(LocalDate fechaIniArriendo) { this.fechaIniArriendo = fechaIniArriendo; }

    public Integer getDiasSolicitados() { return diasSolicitados; }
    public void setDiasSolicitados(Integer diasSolicitados) { this.diasSolicitados = diasSolicitados; }

    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDate fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
}
