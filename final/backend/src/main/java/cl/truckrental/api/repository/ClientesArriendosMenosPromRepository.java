package cl.truckrental.api.repository;

import cl.truckrental.api.model.ClientesArriendosMenosProm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientesArriendosMenosPromRepository
        extends JpaRepository<ClientesArriendosMenosProm, Long> {

    List<ClientesArriendosMenosProm> findByAnnoProceso(Integer annoProceso);
}
