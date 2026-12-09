package cl.truckrental.api.model;

import java.io.Serializable;
import java.util.Objects;

public class HistArriendoAnualId implements Serializable {

    private Integer annoProceso;
    private String nroPatente;

    public HistArriendoAnualId() {
    }

    public HistArriendoAnualId(Integer annoProceso, String nroPatente) {
        this.annoProceso = annoProceso;
        this.nroPatente = nroPatente;
    }

    public Integer getAnnoProceso() { return annoProceso; }
    public void setAnnoProceso(Integer annoProceso) { this.annoProceso = annoProceso; }

    public String getNroPatente() { return nroPatente; }
    public void setNroPatente(String nroPatente) { this.nroPatente = nroPatente; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HistArriendoAnualId that)) return false;
        return Objects.equals(annoProceso, that.annoProceso)
                && Objects.equals(nroPatente, that.nroPatente);
    }

    @Override
    public int hashCode() {
        return Objects.hash(annoProceso, nroPatente);
    }
}
