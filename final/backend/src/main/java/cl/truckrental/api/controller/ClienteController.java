package cl.truckrental.api.controller;

import cl.truckrental.api.dto.ClienteDTO;
import cl.truckrental.api.model.Cliente;
import cl.truckrental.api.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Cliente> listar() { return service.listar(); }

    @GetMapping("/{numrun}")
    public Cliente obtener(@PathVariable Long numrun) { return service.obtener(numrun); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente crear(@Valid @RequestBody ClienteDTO dto) { return service.crear(dto); }

    @PutMapping("/{numrun}")
    public Cliente actualizar(@PathVariable Long numrun,
                              @Valid @RequestBody ClienteDTO dto) {
        return service.actualizar(numrun, dto);
    }

    @DeleteMapping("/{numrun}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long numrun) { service.eliminar(numrun); }
}
