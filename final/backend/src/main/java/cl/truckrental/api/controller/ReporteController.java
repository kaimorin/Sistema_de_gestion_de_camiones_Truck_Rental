package cl.truckrental.api.controller;

import cl.truckrental.api.dto.CalculoArriendoDTO;
import cl.truckrental.api.dto.DetalleArriendoDTO;
import cl.truckrental.api.model.ClientesArriendosMenosProm;
import cl.truckrental.api.model.HistArriendoAnualCamion;
import cl.truckrental.api.model.MontoMulta;
import cl.truckrental.api.service.ReporteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService service;

    public ReporteController(ReporteService service) {
        this.service = service;
    }

    @GetMapping("/calculo")
    public CalculoArriendoDTO calculo(@RequestParam String patente,
                                      @RequestParam Integer dias) {
        return service.calcular(patente, dias);
    }

    @GetMapping("/multa")
    public MontoMulta multa(@RequestParam Integer dias) {
        return service.multa(dias);
    }

    @GetMapping("/historial")
    public List<HistArriendoAnualCamion> historial(@RequestParam(required = false) Integer anio) {
        return service.historial(anio);
    }

    @PostMapping("/historial/procesar")
    public Map<String, Object> procesarHistorial(@RequestParam(required = false) Integer anio) {
        service.procesarHistorial(anio);
        return Map.of("procesado", true, "anio", anio == null ? "TODOS" : anio);
    }

    @PostMapping("/procesar-todo")
    public Map<String, Object> procesarTodo() {
        service.procesarTodo();
        return Map.of("procesado", true);
    }

    @GetMapping("/clientes-bajo-promedio")
    public List<ClientesArriendosMenosProm> clientesBajoPromedio(
            @RequestParam(required = false) Integer anio) {
        return service.clientesBajoPromedio(anio);
    }

    @PostMapping("/clientes-bajo-promedio/procesar")
    public Map<String, Object> procesarClientesBajoPromedio() {
        service.procesarClientesBajoPromedio();
        return Map.of("procesado", true);
    }

    @GetMapping("/detalle/{patente}")
    public List<DetalleArriendoDTO> detalle(@PathVariable String patente) {
        return service.detalleArriendos(patente);
    }
}
