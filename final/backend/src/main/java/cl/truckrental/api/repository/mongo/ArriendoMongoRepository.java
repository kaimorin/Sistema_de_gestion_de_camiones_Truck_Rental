package cl.truckrental.api.repository.mongo;

import cl.truckrental.api.document.ArriendoDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ArriendoMongoRepository extends MongoRepository<ArriendoDocument, String> {

    Optional<ArriendoDocument> findByIdArriendo(Integer idArriendo);

    List<ArriendoDocument> findByCamionNroPatente(String nroPatente);

    List<ArriendoDocument> findByClienteNumrunCli(Long numrunCli);

    void deleteByIdArriendo(Integer idArriendo);
}
