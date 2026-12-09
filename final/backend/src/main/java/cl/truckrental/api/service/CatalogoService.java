package cl.truckrental.api.service;

import cl.truckrental.api.model.*;
import cl.truckrental.api.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogoService {

    private final ComunaRepository comunaRepo;
    private final MarcaRepository marcaRepo;
    private final TipoCamionRepository tipoCamionRepo;
    private final TipoSaludRepository tipoSaludRepo;
    private final EstadoCivilRepository estadoCivilRepo;
    private final CategoriaClienteRepository categoriaClienteRepo;
    private final CategoriaEmpleadoRepository categoriaEmpleadoRepo;
    private final ComisionRepository comisionRepo;
    private final MontoMultaRepository montoMultaRepo;

    public CatalogoService(ComunaRepository comunaRepo,
                           MarcaRepository marcaRepo,
                           TipoCamionRepository tipoCamionRepo,
                           TipoSaludRepository tipoSaludRepo,
                           EstadoCivilRepository estadoCivilRepo,
                           CategoriaClienteRepository categoriaClienteRepo,
                           CategoriaEmpleadoRepository categoriaEmpleadoRepo,
                           ComisionRepository comisionRepo,
                           MontoMultaRepository montoMultaRepo) {
        this.comunaRepo = comunaRepo;
        this.marcaRepo = marcaRepo;
        this.tipoCamionRepo = tipoCamionRepo;
        this.tipoSaludRepo = tipoSaludRepo;
        this.estadoCivilRepo = estadoCivilRepo;
        this.categoriaClienteRepo = categoriaClienteRepo;
        this.categoriaEmpleadoRepo = categoriaEmpleadoRepo;
        this.comisionRepo = comisionRepo;
        this.montoMultaRepo = montoMultaRepo;
    }

    public List<Comuna> comunas() { return comunaRepo.findAll(); }
    public List<Marca> marcas() { return marcaRepo.findAll(); }
    public List<TipoCamion> tiposCamion() { return tipoCamionRepo.findAll(); }
    public List<TipoSalud> tiposSalud() { return tipoSaludRepo.findAll(); }
    public List<EstadoCivil> estadosCivil() { return estadoCivilRepo.findAll(); }
    public List<CategoriaCliente> categoriasCliente() { return categoriaClienteRepo.findAll(); }
    public List<CategoriaEmpleado> categoriasEmpleado() { return categoriaEmpleadoRepo.findAll(); }
    public List<Comision> comisiones() { return comisionRepo.findAll(); }
    public List<MontoMulta> multas() { return montoMultaRepo.findAll(); }
}
