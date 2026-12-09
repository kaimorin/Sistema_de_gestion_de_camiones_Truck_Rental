package cl.truckrental.api.service;

import cl.truckrental.api.document.LogArriendoDocument;
import cl.truckrental.api.model.LogArriendo;
import cl.truckrental.api.repository.LogArriendoRepository;
import cl.truckrental.api.repository.mongo.LogArriendoMongoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogService {

    private final LogArriendoRepository mysqlRepo;
    private final LogArriendoMongoRepository mongoRepo;

    public LogService(LogArriendoRepository mysqlRepo,
                      LogArriendoMongoRepository mongoRepo) {
        this.mysqlRepo = mysqlRepo;
        this.mongoRepo = mongoRepo;
    }

    public List<LogArriendo> listarMysql() {
        return mysqlRepo.findTop100ByOrderByIdLogDesc();
    }

    public List<LogArriendo> listarMysqlPorArriendo(Integer idArriendo) {
        return mysqlRepo.findByIdArriendoOrderByIdLogDesc(idArriendo);
    }

    public List<LogArriendoDocument> listarMongo() {
        return mongoRepo.findAllByOrderByFechaDesc();
    }

    public List<LogArriendoDocument> listarMongoPorArriendo(Integer idArriendo) {
        return mongoRepo.findByIdArriendoOrderByFechaDesc(idArriendo);
    }
}
