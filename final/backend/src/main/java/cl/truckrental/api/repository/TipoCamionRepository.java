package cl.truckrental.api.repository;

import cl.truckrental.api.model.TipoCamion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoCamionRepository extends JpaRepository<TipoCamion, String> {
}
