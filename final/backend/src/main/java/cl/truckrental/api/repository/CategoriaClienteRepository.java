package cl.truckrental.api.repository;

import cl.truckrental.api.model.CategoriaCliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaClienteRepository extends JpaRepository<CategoriaCliente, Integer> {
}
