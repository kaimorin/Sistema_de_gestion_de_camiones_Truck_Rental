package cl.truckrental.api.controller;

import cl.truckrental.api.dto.CamionDTO;
import cl.truckrental.api.model.Camion;
import cl.truckrental.api.service.CamionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/camiones")
public class CamionController {

    private final CamionService service;

    public CamionController(CamionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Camion> listar() { return service.listar(); }

    @GetMapping("/{patente}")
    public Camion obtener(@PathVariable String patente) { return service.obtener(patente); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Camion crear(@Valid @RequestBody CamionDTO dto) { return service.crear(dto); }

    @PutMapping("/{patente}")
    public Camion actualizar(@PathVariable String patente,
                             @Valid @RequestBody CamionDTO dto) {
        return service.actualizar(patente, dto);
    }

    @DeleteMapping("/{patente}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String patente) { service.eliminar(patente); }
}
