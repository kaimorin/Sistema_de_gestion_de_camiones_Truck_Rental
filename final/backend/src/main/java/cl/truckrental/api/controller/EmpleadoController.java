package cl.truckrental.api.controller;

import cl.truckrental.api.dto.EmpleadoDTO;
import cl.truckrental.api.model.Empleado;
import cl.truckrental.api.service.EmpleadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    private final EmpleadoService service;

    public EmpleadoController(EmpleadoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Empleado> listar() { return service.listar(); }

    @GetMapping("/{numrun}")
    public Empleado obtener(@PathVariable Long numrun) { return service.obtener(numrun); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Empleado crear(@Valid @RequestBody EmpleadoDTO dto) { return service.crear(dto); }

    @PutMapping("/{numrun}")
    public Empleado actualizar(@PathVariable Long numrun,
                               @Valid @RequestBody EmpleadoDTO dto) {
        return service.actualizar(numrun, dto);
    }

    @DeleteMapping("/{numrun}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long numrun) { service.eliminar(numrun); }
}
