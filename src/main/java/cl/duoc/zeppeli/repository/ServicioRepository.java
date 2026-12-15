package cl.duoc.zeppeli.repository;

import cl.duoc.zeppeli.dao.ServicioDAO;
import cl.duoc.zeppeli.exception.ValidacionException;
import cl.duoc.zeppeli.model.Cliente;
import cl.duoc.zeppeli.model.EstadoServicio;
import cl.duoc.zeppeli.model.ServicioEvento;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 * Repositorio de negocio que coordina las operaciones de persistencia y reglas de unicidad.
 */
public class ServicioRepository {

    private final ServicioDAO servicioDAO;

    public ServicioRepository(ServicioDAO servicioDAO) {
        this.servicioDAO = Objects.requireNonNull(servicioDAO, "ServicioDAO no puede ser nulo.");
    }

    public List<ServicioEvento> listarTodos() throws SQLException {
        return servicioDAO.listarTodos();
    }

    public ServicioEvento buscarPorCodigo(String codigo) throws SQLException {
        return servicioDAO.buscarPorCodigo(codigo);
    }

    public boolean insertar(ServicioEvento servicio) throws ValidacionException, SQLException {
        if (servicio == null) {
            throw new ValidacionException("El servicio a registrar no puede ser nulo.");
        }
        if (servicioDAO.buscarPorCodigo(servicio.getCodigo()) != null) {
            throw new ValidacionException(
                    "Ya existe un servicio registrado con el código " + servicio.getCodigo() + ".");
        }
        return servicioDAO.insertar(servicio);
    }

    public boolean actualizar(ServicioEvento servicio) throws ValidacionException, SQLException {
        if (servicio == null) {
            throw new ValidacionException("El servicio a actualizar no puede ser nulo.");
        }
        return servicioDAO.actualizar(servicio);
    }

    public boolean eliminar(String codigo) throws SQLException {
        return servicioDAO.eliminar(codigo);
    }

    public List<Cliente> listarClientes() throws SQLException {
        return servicioDAO.listarClientes();
    }

    public Cliente buscarClientePorRut(String rut) throws SQLException {
        return servicioDAO.buscarClientePorRut(rut);
    }

    public boolean insertarCliente(Cliente cliente) throws ValidacionException, SQLException {
        if (cliente == null) {
            throw new ValidacionException("El cliente a registrar no puede ser nulo.");
        }
        if (servicioDAO.buscarClientePorRut(cliente.getRut()) != null) {
            throw new ValidacionException(
                    "Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        return servicioDAO.insertarCliente(cliente);
    }

    /**
     * Cuenta los servicios activos (estado distinto de {@link EstadoServicio#FINALIZADO}) asociados a un RUT.
     */
    public int contarServiciosActivosPorCliente(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            return 0;
        }
        String rutNormalizado = rut.trim().toUpperCase();
        int total = 0;
        for (ServicioEvento servicio : servicioDAO.listarTodos()) {
            if (servicio.getEstado() != EstadoServicio.FINALIZADO
                    && servicio.getCliente().getRut().equalsIgnoreCase(rutNormalizado)) {
                total++;
            }
        }
        return total;
    }

    /**
     * Cuenta los servicios activos (estado distinto de {@link EstadoServicio#FINALIZADO}) de un tipo específico.
     */
    public int contarServiciosActivosPorTipo(Class<? extends ServicioEvento> tipoServicio) throws SQLException {
        if (tipoServicio == null) {
            return 0;
        }
        int total = 0;
        for (ServicioEvento servicio : servicioDAO.listarTodos()) {
            if (servicio.getEstado() != EstadoServicio.FINALIZADO && tipoServicio.isInstance(servicio)) {
                total++;
            }
        }
        return total;
    }
}
