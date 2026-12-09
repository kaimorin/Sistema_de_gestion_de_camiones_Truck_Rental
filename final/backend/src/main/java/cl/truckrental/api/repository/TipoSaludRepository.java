package cl.truckrental.api.repository;

import cl.truckrental.api.model.TipoSalud;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoSaludRepository extends JpaRepository<TipoSalud, String> {
}
