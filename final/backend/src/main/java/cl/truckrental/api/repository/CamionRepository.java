package cl.truckrental.api.repository;

import cl.truckrental.api.model.Camion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CamionRepository extends JpaRepository<Camion, String> {
}
