package cl.truckrental.api.model;

import java.io.Serializable;
import java.util.Objects;

public class BonifArriendosMensualId implements Serializable {

    private Integer annoMes;
    private Long numrunEmp;

    public BonifArriendosMensualId() {
    }

    public BonifArriendosMensualId(Integer annoMes, Long numrunEmp) {
        this.annoMes = annoMes;
        this.numrunEmp = numrunEmp;
    }

    public Integer getAnnoMes() { return annoMes; }
    public void setAnnoMes(Integer annoMes) { this.annoMes = annoMes; }

    public Long getNumrunEmp() { return numrunEmp; }
    public void setNumrunEmp(Long numrunEmp) { this.numrunEmp = numrunEmp; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BonifArriendosMensualId that)) return false;
        return Objects.equals(annoMes, that.annoMes) && Objects.equals(numrunEmp, that.numrunEmp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(annoMes, numrunEmp);
    }
}
