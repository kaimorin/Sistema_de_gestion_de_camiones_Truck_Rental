package cl.truckrental.api.service;

import cl.truckrental.api.dto.ClienteDTO;
import cl.truckrental.api.model.Cliente;
import cl.truckrental.api.repository.CategoriaClienteRepository;
import cl.truckrental.api.repository.ClienteRepository;
import cl.truckrental.api.repository.ComunaRepository;
import cl.truckrental.api.repository.EstadoCivilRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repo;
    private final ComunaRepository comunaRepo;
    private final CategoriaClienteRepository categoriaRepo;
    private final EstadoCivilRepository estadoCivilRepo;

    public ClienteService(ClienteRepository repo,
                          ComunaRepository comunaRepo,
                          CategoriaClienteRepository categoriaRepo,
                          EstadoCivilRepository estadoCivilRepo) {
        this.repo = repo;
        this.comunaRepo = comunaRepo;
        this.categoriaRepo = categoriaRepo;
        this.estadoCivilRepo = estadoCivilRepo;
    }

    public List<Cliente> listar() {
        return repo.findAll();
    }

    public Cliente obtener(Long numrunCli) {
        return repo.findById(numrunCli)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cliente no encontrado: " + numrunCli));
    }

    @Transactional
    public Cliente crear(ClienteDTO dto) {
        if (repo.existsById(dto.getNumrunCli())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un cliente con RUN " + dto.getNumrunCli());
        }
        validarCatalogos(dto);
        Cliente cliente = new Cliente();
        aplicar(cliente, dto);
        return repo.save(cliente);
    }

    @Transactional
    public Cliente actualizar(Long numrunCli, ClienteDTO dto) {
        Cliente cliente = obtener(numrunCli);
        validarCatalogos(dto);
        aplicar(cliente, dto);
        // El RUN de la ruta manda: no permitimos cambiarlo por el body.
        cliente.setNumrunCli(numrunCli);
        return repo.save(cliente);
    }

    @Transactional
    public void eliminar(Long numrunCli) {
        Cliente cliente = obtener(numrunCli);
        repo.delete(cliente);
    }

    private void validarCatalogos(ClienteDTO dto) {
        if (dto.getIdComuna() != null && !comunaRepo.existsById(dto.getIdComuna())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La comuna no existe: " + dto.getIdComuna());
        }
        if (!categoriaRepo.existsById(dto.getIdCategoriaCli())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La categoría de cliente no existe: " + dto.getIdCategoriaCli());
        }
        if (!estadoCivilRepo.existsById(dto.getIdEstadoCivil())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El estado civil no existe: " + dto.getIdEstadoCivil());
        }
    }

    private void aplicar(Cliente c, ClienteDTO dto) {
        c.setNumrunCli(dto.getNumrunCli());
        c.setDvrunCli(dto.getDvrunCli());
        c.setAppaternoCli(dto.getAppaternoCli());
        c.setApmaternoCli(dto.getApmaternoCli());
        c.setPnombreCli(dto.getPnombreCli());
        c.setSnombreCli(dto.getSnombreCli());
        c.setDireccion(dto.getDireccion());
        c.setCelularCli(dto.getCelularCli());
        c.setFonoFijoCli(dto.getFonoFijoCli());
        c.setRenta(dto.getRenta());
        c.setFechaNacCli(dto.getFechaNacCli());
        c.setIdComuna(dto.getIdComuna());
        c.setIdCategoriaCli(dto.getIdCategoriaCli());
        c.setIdEstadoCivil(dto.getIdEstadoCivil());
    }
}
