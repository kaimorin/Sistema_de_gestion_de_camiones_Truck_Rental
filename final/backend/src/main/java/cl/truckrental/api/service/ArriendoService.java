package cl.truckrental.api.service;

import cl.truckrental.api.document.ArriendoDocument;
import cl.truckrental.api.document.CamionEmbedded;
import cl.truckrental.api.document.ClienteEmbedded;
import cl.truckrental.api.document.LogArriendoDocument;
import cl.truckrental.api.dto.ArriendoDTO;
import cl.truckrental.api.model.ArriendoCamion;
import cl.truckrental.api.model.Camion;
import cl.truckrental.api.model.Cliente;
import cl.truckrental.api.model.Marca;
import cl.truckrental.api.model.TipoCamion;
import cl.truckrental.api.repository.ArriendoCamionRepository;
import cl.truckrental.api.repository.CamionRepository;
import cl.truckrental.api.repository.ClienteRepository;
import cl.truckrental.api.repository.MarcaRepository;
import cl.truckrental.api.repository.TipoCamionRepository;
import cl.truckrental.api.repository.mongo.ArriendoMongoRepository;
import cl.truckrental.api.repository.mongo.LogArriendoMongoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class ArriendoService {

    private final ArriendoCamionRepository arriendoRepo;
    private final ClienteRepository clienteRepo;
    private final CamionRepository camionRepo;
    private final MarcaRepository marcaRepo;
    private final TipoCamionRepository tipoCamionRepo;
    private final ArriendoMongoRepository mongoRepo;
    private final LogArriendoMongoRepository logMongoRepo;

    public ArriendoService(ArriendoCamionRepository arriendoRepo,
                           ClienteRepository clienteRepo,
                           CamionRepository camionRepo,
                           MarcaRepository marcaRepo,
                           TipoCamionRepository tipoCamionRepo,
                           ArriendoMongoRepository mongoRepo,
                           LogArriendoMongoRepository logMongoRepo) {
        this.arriendoRepo = arriendoRepo;
        this.clienteRepo = clienteRepo;
        this.camionRepo = camionRepo;
        this.marcaRepo = marcaRepo;
        this.tipoCamionRepo = tipoCamionRepo;
        this.mongoRepo = mongoRepo;
        this.logMongoRepo = logMongoRepo;
    }

    public List<ArriendoCamion> listar() {
        return arriendoRepo.findAll();
    }

    public ArriendoCamion obtener(Integer idArriendo) {
        return arriendoRepo.findById(idArriendo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Arriendo no encontrado: " + idArriendo));
    }

    @Transactional
    public ArriendoCamion crear(ArriendoDTO dto) {
        Cliente cliente = buscarCliente(dto.getNumrunCli());
        Camion camion = buscarCamion(dto.getNroPatente());

        ArriendoCamion arriendo = new ArriendoCamion();
        aplicar(arriendo, dto);

        // 1) MySQL (el trigger trg_arriendo_ai escribe log_arriendo nivel FILA)
        ArriendoCamion guardado = arriendoRepo.save(arriendo);

        // 2) MongoDB: documento espejo + log nivel SENTENCIA
        sincronizarDocumento(guardado, cliente, camion);
        registrarLogMongo("SENTENCIA", "INSERT", guardado.getIdArriendo());

        return guardado;
    }

    @Transactional
    public ArriendoCamion actualizar(Integer idArriendo, ArriendoDTO dto) {
        ArriendoCamion arriendo = obtener(idArriendo);
        Cliente cliente = buscarCliente(dto.getNumrunCli());
        Camion camion = buscarCamion(dto.getNroPatente());

        aplicar(arriendo, dto);
        ArriendoCamion guardado = arriendoRepo.save(arriendo);

        sincronizarDocumento(guardado, cliente, camion);
        registrarLogMongo("SENTENCIA", "UPDATE", guardado.getIdArriendo());

        return guardado;
    }

    @Transactional
    public void eliminar(Integer idArriendo) {
        ArriendoCamion arriendo = obtener(idArriendo);
        arriendoRepo.delete(arriendo);
        mongoRepo.deleteByIdArriendo(idArriendo);
        registrarLogMongo("SENTENCIA", "DELETE", idArriendo);
    }

    // ------------------------------------------------------------
    // Lectura y mantenimiento de la copia MongoDB
    // ------------------------------------------------------------

    public List<ArriendoDocument> listarMongo() {
        return mongoRepo.findAll();
    }

    public List<ArriendoDocument> listarMongoPorPatente(String nroPatente) {
        return mongoRepo.findByCamionNroPatente(nroPatente);
    }

    public List<ArriendoDocument> listarMongoPorCliente(Long numrunCli) {
        return mongoRepo.findByClienteNumrunCli(numrunCli);
    }

    public ArriendoDocument obtenerMongo(Integer idArriendo) {
        return mongoRepo.findByIdArriendo(idArriendo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Documento de arriendo no encontrado en MongoDB: " + idArriendo));
    }

    /**
     * Reconstruye la colección de MongoDB a partir de los arriendos de MySQL.
     * Útil si Mongo se cayó durante alguna escritura o si se sembró solo MySQL.
     */
    @Transactional(readOnly = true)
    public int sincronizarMongo() {
        List<ArriendoCamion> arriendos = arriendoRepo.findAll();
        for (ArriendoCamion arriendo : arriendos) {
            Cliente cliente = clienteRepo.findById(arriendo.getNumrunCli()).orElse(null);
            Camion camion = camionRepo.findById(arriendo.getNroPatente()).orElse(null);
            if (cliente != null && camion != null) {
                sincronizarDocumento(arriendo, cliente, camion);
            }
        }
        return arriendos.size();
    }

    private Cliente buscarCliente(Long numrunCli) {
        return clienteRepo.findById(numrunCli)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "El cliente no existe: " + numrunCli));
    }

    private Camion buscarCamion(String nroPatente) {
        return camionRepo.findById(nroPatente)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "El camión no existe: " + nroPatente));
    }

    private void aplicar(ArriendoCamion a, ArriendoDTO dto) {
        a.setNroPatente(dto.getNroPatente());
        a.setNumrunCli(dto.getNumrunCli());
        a.setFechaIniArriendo(dto.getFechaIniArriendo());
        a.setDiasSolicitados(dto.getDiasSolicitados());
        a.setFechaDevolucion(dto.getFechaDevolucion());
    }

    private void sincronizarDocumento(ArriendoCamion a, Cliente cliente, Camion camion) {
        ArriendoDocument doc = mongoRepo.findByIdArriendo(a.getIdArriendo())
                .orElseGet(ArriendoDocument::new);

        doc.setIdArriendo(a.getIdArriendo());
        doc.setFechaIniArriendo(a.getFechaIniArriendo());
        doc.setDiasSolicitados(a.getDiasSolicitados());
        doc.setFechaDevolucion(a.getFechaDevolucion());

        String nombre = (cliente.getPnombreCli() + " " + cliente.getAppaternoCli()).trim();
        doc.setCliente(new ClienteEmbedded(
                cliente.getNumrunCli(), nombre, cliente.getIdComuna()));

        String marca = marcaRepo.findById(camion.getIdMarca())
                .map(Marca::getNombreMarca).orElse(null);
        String tipo = tipoCamionRepo.findById(camion.getIdTipoCamion())
                .map(TipoCamion::getNombreTipoCamion).orElse(null);
        doc.setCamion(new CamionEmbedded(
                camion.getNroPatente(), marca, tipo, camion.getValorArriendoDia()));

        mongoRepo.save(doc);
    }

    private void registrarLogMongo(String nivel, String operacion, Integer idArriendo) {
        LogArriendoDocument log = new LogArriendoDocument();
        log.setNivel(nivel);
        log.setOperacion(operacion);
        log.setIdArriendo(idArriendo);
        log.setFecha(Instant.now());
        log.setUsuario("backend");
        logMongoRepo.save(log);
    }
}
