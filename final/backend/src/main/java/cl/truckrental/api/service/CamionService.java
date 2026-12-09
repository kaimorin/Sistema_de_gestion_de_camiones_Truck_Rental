package cl.truckrental.api.service;

import cl.truckrental.api.dto.CamionDTO;
import cl.truckrental.api.model.Camion;
import cl.truckrental.api.repository.CamionRepository;
import cl.truckrental.api.repository.EmpleadoRepository;
import cl.truckrental.api.repository.MarcaRepository;
import cl.truckrental.api.repository.TipoCamionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CamionService {

    private final CamionRepository repo;
    private final TipoCamionRepository tipoCamionRepo;
    private final MarcaRepository marcaRepo;
    private final EmpleadoRepository empleadoRepo;

    public CamionService(CamionRepository repo,
                         TipoCamionRepository tipoCamionRepo,
                         MarcaRepository marcaRepo,
                         EmpleadoRepository empleadoRepo) {
        this.repo = repo;
        this.tipoCamionRepo = tipoCamionRepo;
        this.marcaRepo = marcaRepo;
        this.empleadoRepo = empleadoRepo;
    }

    public List<Camion> listar() {
        return repo.findAll();
    }

    public Camion obtener(String nroPatente) {
        return repo.findById(nroPatente)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Camión no encontrado: " + nroPatente));
    }

    @Transactional
    public Camion crear(CamionDTO dto) {
        if (repo.existsById(dto.getNroPatente())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un camión con patente " + dto.getNroPatente());
        }
        validarCatalogos(dto);
        Camion camion = new Camion();
        aplicar(camion, dto);
        return repo.save(camion);
    }

    @Transactional
    public Camion actualizar(String nroPatente, CamionDTO dto) {
        Camion camion = obtener(nroPatente);
        validarCatalogos(dto);
        aplicar(camion, dto);
        // La patente de la ruta manda: no permitimos cambiarla por el body.
        camion.setNroPatente(nroPatente);
        return repo.save(camion);
    }

    @Transactional
    public void eliminar(String nroPatente) {
        Camion camion = obtener(nroPatente);
        repo.delete(camion);
    }

    private void validarCatalogos(CamionDTO dto) {
        if (!tipoCamionRepo.existsById(dto.getIdTipoCamion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El tipo de camión no existe: " + dto.getIdTipoCamion());
        }
        if (!marcaRepo.existsById(dto.getIdMarca())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La marca no existe: " + dto.getIdMarca());
        }
        if (dto.getNumrunEmp() != null && !empleadoRepo.existsById(dto.getNumrunEmp())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El empleado no existe: " + dto.getNumrunEmp());
        }
    }

    private void aplicar(Camion c, CamionDTO dto) {
        c.setNroPatente(dto.getNroPatente());
        c.setColor(dto.getColor());
        c.setMotor(dto.getMotor());
        c.setAnio(dto.getAnio());
        c.setValorArriendoDia(dto.getValorArriendoDia());
        c.setValorGarantiaDia(dto.getValorGarantiaDia());
        c.setIdTipoCamion(dto.getIdTipoCamion());
        c.setNumrunEmp(dto.getNumrunEmp());
        c.setIdMarca(dto.getIdMarca());
    }
}
