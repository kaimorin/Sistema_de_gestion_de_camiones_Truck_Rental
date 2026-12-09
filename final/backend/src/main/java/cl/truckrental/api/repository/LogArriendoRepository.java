package cl.truckrental.api.repository;

import cl.truckrental.api.model.LogArriendo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogArriendoRepository extends JpaRepository<LogArriendo, Long> {

    List<LogArriendo> findTop100ByOrderByIdLogDesc();

    List<LogArriendo> findByIdArriendoOrderByIdLogDesc(Integer idArriendo);
}
