package cl.truckrental.api.repository;

import cl.truckrental.api.model.BonifArriendosMensual;
import cl.truckrental.api.model.BonifArriendosMensualId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BonifArriendosMensualRepository
        extends JpaRepository<BonifArriendosMensual, BonifArriendosMensualId> {
}
