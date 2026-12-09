package cl.truckrental.api.controller;

import cl.truckrental.api.model.*;
import cl.truckrental.api.service.CatalogoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogos")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping("/comunas")
    public List<Comuna> comunas() { return service.comunas(); }

    @GetMapping("/marcas")
    public List<Marca> marcas() { return service.marcas(); }

    @GetMapping("/tipos-camion")
    public List<TipoCamion> tiposCamion() { return service.tiposCamion(); }

    @GetMapping("/tipos-salud")
    public List<TipoSalud> tiposSalud() { return service.tiposSalud(); }

    @GetMapping("/estados-civil")
    public List<EstadoCivil> estadosCivil() { return service.estadosCivil(); }

    @GetMapping("/categorias-cliente")
    public List<CategoriaCliente> categoriasCliente() { return service.categoriasCliente(); }

    @GetMapping("/categorias-empleado")
    public List<CategoriaEmpleado> categoriasEmpleado() { return service.categoriasEmpleado(); }

    @GetMapping("/comisiones")
    public List<Comision> comisiones() { return service.comisiones(); }

    @GetMapping("/multas")
    public List<MontoMulta> multas() { return service.multas(); }
}
