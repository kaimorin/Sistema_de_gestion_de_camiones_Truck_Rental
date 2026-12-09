package cl.truckrental.api.service;

import cl.truckrental.api.dto.CalculoArriendoDTO;
import cl.truckrental.api.dto.DetalleArriendoDTO;
import cl.truckrental.api.model.Camion;
import cl.truckrental.api.model.ClientesArriendosMenosProm;
import cl.truckrental.api.model.Comision;
import cl.truckrental.api.model.HistArriendoAnualCamion;
import cl.truckrental.api.model.MontoMulta;
import cl.truckrental.api.repository.CamionRepository;
import cl.truckrental.api.repository.ClientesArriendosMenosPromRepository;
import cl.truckrental.api.repository.ComisionRepository;
import cl.truckrental.api.repository.HistArriendoAnualCamionRepository;
import cl.truckrental.api.repository.MontoMultaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReporteService {

    private final CamionRepository camionRepo;
    private final ComisionRepository comisionRepo;
    private final MontoMultaRepository multaRepo;
    private final HistArriendoAnualCamionRepository histRepo;
    private final ClientesArriendosMenosPromRepository clientesRepo;
    private final JdbcTemplate jdbc;

    public ReporteService(CamionRepository camionRepo,
                          ComisionRepository comisionRepo,
                          MontoMultaRepository multaRepo,
                          HistArriendoAnualCamionRepository histRepo,
                          ClientesArriendosMenosPromRepository clientesRepo,
                          JdbcTemplate jdbc) {
        this.camionRepo = camionRepo;
        this.comisionRepo = comisionRepo;
        this.multaRepo = multaRepo;
        this.histRepo = histRepo;
        this.clientesRepo = clientesRepo;
        this.jdbc = jdbc;
    }

    // Equivalente a FN_VALOR_ARRIENDO + PKG_TRUCK_RENTAL.fn_comision
    public CalculoArriendoDTO calcular(String nroPatente, Integer dias) {
        Camion camion = camionRepo.findById(nroPatente)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Camión no encontrado: " + nroPatente));

        int valor = camion.getValorArriendoDia() * dias;
        int porc = comisionRepo.buscarPorDias(dias)
                .map(Comision::getPorcComision)
                .orElse(0);
        int comision = (int) Math.round(valor * porc / 100.0);

        return new CalculoArriendoDTO(
                nroPatente, dias, camion.getValorArriendoDia(),
                valor, porc, comision, valor + comision);
    }

    // Equivalente a la tabla MONTO_MULTAS
    public MontoMulta multa(Integer diasAtraso) {
        return multaRepo.buscarPorDiasAtraso(diasAtraso)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No hay multa definida para " + diasAtraso + " días de atraso"));
    }

    // Lee HIST_ARRIENDO_ANUAL_CAMION
    public List<HistArriendoAnualCamion> historial(Integer anio) {
        return anio == null ? histRepo.findAll() : histRepo.findByAnnoProceso(anio);
    }

    // Ejecuta el procedimiento sp_historial_camiones
    public void procesarHistorial(Integer anio) {
        jdbc.update("CALL sp_historial_camiones(?)", anio);
    }

    // Ejecuta el procedimiento sp_procesar_todo
    public void procesarTodo() {
        jdbc.update("CALL sp_procesar_todo()");
    }

    // Lee CLIENTES_ARRIENDOS_MENOS_PROM
    public List<ClientesArriendosMenosProm> clientesBajoPromedio(Integer anio) {
        return anio == null ? clientesRepo.findAll() : clientesRepo.findByAnnoProceso(anio);
    }

    // Ejecuta el procedimiento sp_clientes_bajo_promedio
    public void procesarClientesBajoPromedio() {
        jdbc.update("CALL sp_clientes_bajo_promedio()");
    }

    // Equivalente a PKG_TRUCK_RENTAL.sp_detalle_arriendos
    public List<DetalleArriendoDTO> detalleArriendos(String nroPatente) {
        String sql = """
                SELECT a.id_arriendo,
                       a.dias_solicitados,
                       ROUND(c.valor_arriendo_dia * a.dias_solicitados
                             * IFNULL(cm.porc_comision, 0) / 100) AS comision
                  FROM arriendo_camion a
                  JOIN camion c ON c.nro_patente = a.nro_patente
                  LEFT JOIN comision cm
                    ON a.dias_solicitados BETWEEN cm.dia_ini_arriendo AND cm.dia_fin_arriendo
                 WHERE a.nro_patente = ?
                 ORDER BY a.id_arriendo
                """;

        return jdbc.query(sql, (rs, rowNum) -> new DetalleArriendoDTO(
                rs.getInt("id_arriendo"),
                rs.getObject("dias_solicitados", Integer.class),
                rs.getObject("comision", Integer.class)
        ), nroPatente);
    }
}
