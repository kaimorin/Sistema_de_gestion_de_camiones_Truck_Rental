package cl.truckrental.api.repository;

import cl.truckrental.api.model.ArriendoCamion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArriendoCamionRepository extends JpaRepository<ArriendoCamion, Integer> {

    List<ArriendoCamion> findByNroPatente(String nroPatente);

    List<ArriendoCamion> findByNumrunCli(Long numrunCli);
}
