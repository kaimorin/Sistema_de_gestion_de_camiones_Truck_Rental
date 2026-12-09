package cl.truckrental.api.dto;

public class ClientePromedioDTO {

    private Long numrunCli;
    private String nombre;
    private Long totalArriendos;

    public ClientePromedioDTO() {
    }

    public ClientePromedioDTO(Long numrunCli, String nombre, Long totalArriendos) {
        this.numrunCli = numrunCli;
        this.nombre = nombre;
        this.totalArriendos = totalArriendos;
    }

    public Long getNumrunCli() { return numrunCli; }
    public void setNumrunCli(Long numrunCli) { this.numrunCli = numrunCli; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Long getTotalArriendos() { return totalArriendos; }
    public void setTotalArriendos(Long totalArriendos) { this.totalArriendos = totalArriendos; }
}
