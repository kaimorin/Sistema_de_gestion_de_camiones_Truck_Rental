package cl.truckrental.api.controller;

import cl.truckrental.api.document.ArriendoDocument;
import cl.truckrental.api.dto.ArriendoDTO;
import cl.truckrental.api.model.ArriendoCamion;
import cl.truckrental.api.service.ArriendoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/arriendos")
public class ArriendoController {

    private final ArriendoService service;

    public ArriendoController(ArriendoService service) {
        this.service = service;
    }

    // ---------- MySQL ----------

    @GetMapping
    public List<ArriendoCamion> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ArriendoCamion obtener(@PathVariable Integer id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArriendoCamion crear(@Valid @RequestBody ArriendoDTO dto) { return service.crear(dto); }

    @PutMapping("/{id}")
    public ArriendoCamion actualizar(@PathVariable Integer id,
                                     @Valid @RequestBody ArriendoDTO dto) {
        return service.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) { service.eliminar(id); }

    // ---------- MongoDB ----------

    @GetMapping("/mongo")
    public List<ArriendoDocument> listarMongo() { return service.listarMongo(); }

    @GetMapping("/mongo/{id}")
    public ArriendoDocument obtenerMongo(@PathVariable Integer id) { return service.obtenerMongo(id); }

    @GetMapping("/mongo/patente/{patente}")
    public List<ArriendoDocument> listarMongoPorPatente(@PathVariable String patente) {
        return service.listarMongoPorPatente(patente);
    }

    @GetMapping("/mongo/cliente/{numrun}")
    public List<ArriendoDocument> listarMongoPorCliente(@PathVariable Long numrun) {
        return service.listarMongoPorCliente(numrun);
    }

    @PostMapping("/mongo/sincronizar")
    public Map<String, Object> sincronizarMongo() {
        int total = service.sincronizarMongo();
        return Map.of("arriendosSincronizados", total);
    }
}
