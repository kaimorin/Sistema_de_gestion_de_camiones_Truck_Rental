package cl.truckrental.api.repository;

import cl.truckrental.api.model.MontoMulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MontoMultaRepository extends JpaRepository<MontoMulta, Integer> {

    @Query("SELECT m FROM MontoMulta m WHERE :dias BETWEEN m.diaIniAtraso AND m.diaFinAtraso")
    Optional<MontoMulta> buscarPorDiasAtraso(@Param("dias") Integer dias);
}
