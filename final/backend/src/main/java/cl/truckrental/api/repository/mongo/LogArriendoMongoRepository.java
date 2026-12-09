package cl.truckrental.api.repository.mongo;

import cl.truckrental.api.document.LogArriendoDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LogArriendoMongoRepository extends MongoRepository<LogArriendoDocument, String> {

    List<LogArriendoDocument> findAllByOrderByFechaDesc();

    List<LogArriendoDocument> findByIdArriendoOrderByFechaDesc(Integer idArriendo);
}
