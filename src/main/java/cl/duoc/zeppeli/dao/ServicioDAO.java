package cl.duoc.zeppeli.dao;

import cl.duoc.zeppeli.model.Cliente;
import cl.duoc.zeppeli.model.ServicioEvento;
import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de acceso a datos (DAO) para la gestión de servicios de evento y clientes.
 */
public interface ServicioDAO {

    List<ServicioEvento> listarTodos() throws SQLException;

    ServicioEvento buscarPorCodigo(String codigo) throws SQLException;

    boolean insertar(ServicioEvento servicio) throws SQLException;

    boolean actualizar(ServicioEvento servicio) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;

    List<Cliente> listarClientes() throws SQLException;

    Cliente buscarClientePorRut(String rut) throws SQLException;

    boolean insertarCliente(Cliente cliente) throws SQLException;
}
