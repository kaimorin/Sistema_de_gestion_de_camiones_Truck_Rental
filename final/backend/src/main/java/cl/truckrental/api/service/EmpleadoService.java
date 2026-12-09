package cl.truckrental.api.service;

import cl.truckrental.api.dto.EmpleadoDTO;
import cl.truckrental.api.model.Empleado;
import cl.truckrental.api.repository.CategoriaEmpleadoRepository;
import cl.truckrental.api.repository.ComunaRepository;
import cl.truckrental.api.repository.EmpleadoRepository;
import cl.truckrental.api.repository.EstadoCivilRepository;
import cl.truckrental.api.repository.TipoSaludRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmpleadoService {

    private final EmpleadoRepository repo;
    private final ComunaRepository comunaRepo;
    private final TipoSaludRepository tipoSaludRepo;
    private final EstadoCivilRepository estadoCivilRepo;
    private final CategoriaEmpleadoRepository categoriaRepo;

    public EmpleadoService(EmpleadoRepository repo,
                           ComunaRepository comunaRepo,
                           TipoSaludRepository tipoSaludRepo,
                           EstadoCivilRepository estadoCivilRepo,
                           CategoriaEmpleadoRepository categoriaRepo) {
        this.repo = repo;
        this.comunaRepo = comunaRepo;
        this.tipoSaludRepo = tipoSaludRepo;
        this.estadoCivilRepo = estadoCivilRepo;
        this.categoriaRepo = categoriaRepo;
    }

    public List<Empleado> listar() {
        return repo.findAll();
    }

    public Empleado obtener(Long numrunEmp) {
        return repo.findById(numrunEmp)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Empleado no encontrado: " + numrunEmp));
    }

    @Transactional
    public Empleado crear(EmpleadoDTO dto) {
        if (repo.existsById(dto.getNumrunEmp())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un empleado con RUN " + dto.getNumrunEmp());
        }
        validarCatalogos(dto);
        Empleado empleado = new Empleado();
        aplicar(empleado, dto);
        return repo.save(empleado);
    }

    @Transactional
    public Empleado actualizar(Long numrunEmp, EmpleadoDTO dto) {
        Empleado empleado = obtener(numrunEmp);
        validarCatalogos(dto);
        aplicar(empleado, dto);
        // El RUN de la ruta manda: no permitimos cambiarlo por el body.
        empleado.setNumrunEmp(numrunEmp);
        return repo.save(empleado);
    }

    @Transactional
    public void eliminar(Long numrunEmp) {
        Empleado empleado = obtener(numrunEmp);
        repo.delete(empleado);
    }

    private void validarCatalogos(EmpleadoDTO dto) {
        if (dto.getIdComuna() != null && !comunaRepo.existsById(dto.getIdComuna())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La comuna no existe: " + dto.getIdComuna());
        }
        if (!tipoSaludRepo.existsById(dto.getIdTipoSal())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El tipo de salud no existe: " + dto.getIdTipoSal());
        }
        if (!estadoCivilRepo.existsById(dto.getIdEstadoCivil())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El estado civil no existe: " + dto.getIdEstadoCivil());
        }
        if (!categoriaRepo.existsById(dto.getIdCategoriaEmp())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La categoría de empleado no existe: " + dto.getIdCategoriaEmp());
        }
    }

    private void aplicar(Empleado e, EmpleadoDTO dto) {
        e.setNumrunEmp(dto.getNumrunEmp());
        e.setDvrunEmp(dto.getDvrunEmp());
        e.setAppaternoEmp(dto.getAppaternoEmp());
        e.setApmaternoEmp(dto.getApmaternoEmp());
        e.setPnombreEmp(dto.getPnombreEmp());
        e.setSnombreEmp(dto.getSnombreEmp());
        e.setDireccionEmp(dto.getDireccionEmp());
        e.setSexo(dto.getSexo());
        e.setCelularEmp(dto.getCelularEmp());
        e.setFonoFijoEmp(dto.getFonoFijoEmp());
        e.setFechaNac(dto.getFechaNac());
        e.setFechaContrato(dto.getFechaContrato());
        e.setSueldoBase(dto.getSueldoBase());
        e.setIdComuna(dto.getIdComuna());
        e.setIdTipoSal(dto.getIdTipoSal());
        e.setIdEstadoCivil(dto.getIdEstadoCivil());
        e.setIdCategoriaEmp(dto.getIdCategoriaEmp());
    }
}
