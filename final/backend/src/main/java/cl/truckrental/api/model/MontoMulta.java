package cl.truckrental.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "monto_multas")
public class MontoMulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_multa")
    private Integer idMulta;

    @Column(name = "dia_ini_atraso", nullable = false)
    private Integer diaIniAtraso;

    @Column(name = "dia_fin_atraso", nullable = false)
    private Integer diaFinAtraso;

    @Column(name = "monto_multa", nullable = false)
    private Integer montoMulta;

    public Integer getIdMulta() { return idMulta; }
    public void setIdMulta(Integer idMulta) { this.idMulta = idMulta; }

    public Integer getDiaIniAtraso() { return diaIniAtraso; }
    public void setDiaIniAtraso(Integer diaIniAtraso) { this.diaIniAtraso = diaIniAtraso; }

    public Integer getDiaFinAtraso() { return diaFinAtraso; }
    public void setDiaFinAtraso(Integer diaFinAtraso) { this.diaFinAtraso = diaFinAtraso; }

    public Integer getMontoMulta() { return montoMulta; }
    public void setMontoMulta(Integer montoMulta) { this.montoMulta = montoMulta; }
}
