package cl.truckrental.api.repository;

import cl.truckrental.api.model.HistArriendoAnualCamion;
import cl.truckrental.api.model.HistArriendoAnualId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistArriendoAnualCamionRepository
        extends JpaRepository<HistArriendoAnualCamion, HistArriendoAnualId> {

    List<HistArriendoAnualCamion> findByAnnoProceso(Integer annoProceso);
}
