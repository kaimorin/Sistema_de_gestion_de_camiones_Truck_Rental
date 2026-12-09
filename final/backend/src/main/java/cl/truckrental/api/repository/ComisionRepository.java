package cl.truckrental.api.repository;

import cl.truckrental.api.model.Comision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ComisionRepository extends JpaRepository<Comision, Integer> {

    @Query("SELECT c FROM Comision c WHERE :dias BETWEEN c.diaIniArriendo AND c.diaFinArriendo")
    Optional<Comision> buscarPorDias(@Param("dias") Integer dias);
}
