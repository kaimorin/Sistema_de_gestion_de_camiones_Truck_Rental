package cl.truckrental.api.dto;

import jakarta.validation.constraints.*;

public class CamionDTO {

    @NotBlank(message = "La patente es obligatoria")
    @Size(max = 6, message = "La patente debe tener máximo 6 caracteres")
    private String nroPatente;

    @NotBlank(message = "El color es obligatorio")
    @Size(max = 15)
    private String color;

    @NotBlank(message = "El motor es obligatorio")
    @Size(max = 5)
    private String motor;

    @Min(value = 1900, message = "El año no es válido")
    @Max(value = 2100, message = "El año no es válido")
    private Integer anio;

    @NotNull(message = "El valor de arriendo diario es obligatorio")
    @Min(value = 1, message = "El valor de arriendo diario debe ser mayor a 0")
    private Integer valorArriendoDia;

    @Min(value = 0, message = "La garantía no puede ser negativa")
    private Integer valorGarantiaDia;

    @NotBlank(message = "El tipo de camión es obligatorio")
    @Size(max = 1)
    private String idTipoCamion;

    private Long numrunEmp;

    @NotNull(message = "La marca es obligatoria")
    private Integer idMarca;

    public String getNroPatente() { return nroPatente; }
    public void setNroPatente(String nroPatente) { this.nroPatente = nroPatente; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getMotor() { return motor; }
    public void setMotor(String motor) { this.motor = motor; }

    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }

    public Integer getValorArriendoDia() { return valorArriendoDia; }
    public void setValorArriendoDia(Integer valorArriendoDia) { this.valorArriendoDia = valorArriendoDia; }

    public Integer getValorGarantiaDia() { return valorGarantiaDia; }
    public void setValorGarantiaDia(Integer valorGarantiaDia) { this.valorGarantiaDia = valorGarantiaDia; }

    public String getIdTipoCamion() { return idTipoCamion; }
    public void setIdTipoCamion(String idTipoCamion) { this.idTipoCamion = idTipoCamion; }

    public Long getNumrunEmp() { return numrunEmp; }
    public void setNumrunEmp(Long numrunEmp) { this.numrunEmp = numrunEmp; }

    public Integer getIdMarca() { return idMarca; }
    public void setIdMarca(Integer idMarca) { this.idMarca = idMarca; }
}
