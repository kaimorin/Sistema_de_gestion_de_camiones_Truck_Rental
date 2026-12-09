package cl.truckrental.api.controller;

import cl.truckrental.api.document.LogArriendoDocument;
import cl.truckrental.api.model.LogArriendo;
import cl.truckrental.api.service.LogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final LogService service;

    public LogController(LogService service) {
        this.service = service;
    }

    @GetMapping("/mysql")
    public List<LogArriendo> mysql() { return service.listarMysql(); }

    @GetMapping("/mysql/arriendo/{id}")
    public List<LogArriendo> mysqlPorArriendo(@PathVariable Integer id) {
        return service.listarMysqlPorArriendo(id);
    }

    @GetMapping("/mongo")
    public List<LogArriendoDocument> mongo() { return service.listarMongo(); }

    @GetMapping("/mongo/arriendo/{id}")
    public List<LogArriendoDocument> mongoPorArriendo(@PathVariable Integer id) {
        return service.listarMongoPorArriendo(id);
    }
}
