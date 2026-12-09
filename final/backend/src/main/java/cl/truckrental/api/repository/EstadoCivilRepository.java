package cl.truckrental.api.repository;

import cl.truckrental.api.model.EstadoCivil;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadoCivilRepository extends JpaRepository<EstadoCivil, Integer> {
}
