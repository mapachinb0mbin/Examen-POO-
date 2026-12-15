package cl.duoc.zeppeli.dao;

import cl.duoc.zeppeli.exception.ValidacionException;
import cl.duoc.zeppeli.model.CajaCatering;
import cl.duoc.zeppeli.model.Cliente;
import cl.duoc.zeppeli.model.CoffeeBreak;
import cl.duoc.zeppeli.model.EstadoServicio;
import cl.duoc.zeppeli.model.ServicioEvento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC para MySQL de {@link ServicioDAO}.
 */
public class ServicioDAOMySQL implements ServicioDAO {

    private static final String SQL_SELECT_BASE =
            "SELECT s.codigo, s.rut_cliente, s.tipo_servicio, s.nombre, s.cantidad, s.estado, "
                    + "s.asistentes, s.tipo_cafe, s.modalidad_montaje, s.variedad_surtido, s.tipo_empaque, "
                    + "c.rut, c.nombre_completo, c.telefono, c.correo "
                    + "FROM servicio_evento s "
                    + "INNER JOIN cliente c ON s.rut_cliente = c.rut ";

    private static final String SQL_LISTAR_TODOS = SQL_SELECT_BASE + "ORDER BY s.codigo ASC";
    private static final String SQL_BUSCAR_POR_CODIGO = SQL_SELECT_BASE + "WHERE s.codigo = ?";

    private static final String SQL_INSERTAR_SERVICIO =
            "INSERT INTO servicio_evento "
                    + "(codigo, rut_cliente, tipo_servicio, nombre, cantidad, estado, "
                    + "asistentes, tipo_cafe, modalidad_montaje, variedad_surtido, tipo_empaque) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR_SERVICIO =
            "UPDATE servicio_evento SET "
                    + "rut_cliente = ?, tipo_servicio = ?, nombre = ?, cantidad = ?, estado = ?, "
                    + "asistentes = ?, tipo_cafe = ?, modalidad_montaje = ?, "
                    + "variedad_surtido = ?, tipo_empaque = ? "
                    + "WHERE codigo = ?";

    private static final String SQL_ELIMINAR_SERVICIO =
            "DELETE FROM servicio_evento WHERE codigo = ?";

    private static final String SQL_LISTAR_CLIENTES =
            "SELECT rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo ASC";

    private static final String SQL_BUSCAR_CLIENTE_RUT =
            "SELECT rut, nombre_completo, telefono, correo FROM cliente WHERE rut = ?";

    private static final String SQL_INSERTAR_CLIENTE =
            "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";

    @Override
    public List<ServicioEvento> listarTodos() throws SQLException {
        List<ServicioEvento> servicios = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_TODOS);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                servicios.add(mapearServicio(rs));
            }
        }
        return servicios;
    }

    @Override
    public ServicioEvento buscarPorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        try (Connection conn = ConexionBD.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_POR_CODIGO)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearServicio(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean insertar(ServicioEvento servicio) throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR_SERVICIO)) {
            ps.setString(1, servicio.getCodigo());
            cargarParametrosComunesYPropios(ps, servicio, 2);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(ServicioEvento servicio) throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_SERVICIO)) {
            cargarParametrosComunesYPropios(ps, servicio, 1);
            ps.setString(11, servicio.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return false;
        }
        try (Connection conn = ConexionBD.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR_SERVICIO)) {
            ps.setString(1, codigo.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Cliente> listarClientes() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_CLIENTES);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
        }
        return clientes;
    }

    @Override
    public Cliente buscarClientePorRut(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            return null;
        }
        try (Connection conn = ConexionBD.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_CLIENTE_RUT)) {
            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean insertarCliente(Cliente cliente) throws SQLException {
        try (Connection conn = ConexionBD.obtenerConexion();
                PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR_CLIENTE)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            return ps.executeUpdate() > 0;
        }
    }

    private void cargarParametrosComunesYPropios(PreparedStatement ps, ServicioEvento servicio, int offset)
            throws SQLException {
        ps.setString(offset, servicio.getCliente().getRut());
        ps.setString(offset + 2, servicio.getNombre());
        ps.setInt(offset + 3, servicio.getCantidad());
        ps.setString(offset + 4, servicio.getEstado().name());

        if (servicio instanceof CoffeeBreak cb) {
            ps.setString(offset + 1, "COFFEE_BREAK");
            ps.setInt(offset + 5, cb.getAsistentes());
            ps.setString(offset + 6, cb.getTipoCafe());
            ps.setString(offset + 7, cb.getModalidadMontaje());
            ps.setNull(offset + 8, Types.VARCHAR);
            ps.setNull(offset + 9, Types.VARCHAR);
        } else if (servicio instanceof CajaCatering cc) {
            ps.setString(offset + 1, "CAJA_CATERING");
            ps.setNull(offset + 5, Types.INTEGER);
            ps.setNull(offset + 6, Types.VARCHAR);
            ps.setNull(offset + 7, Types.VARCHAR);
            ps.setString(offset + 8, cc.getVariedadSurtido());
            ps.setString(offset + 9, cc.getTipoEmpaque());
        } else {
            throw new SQLException("Tipo de servicio no soportado: " + servicio.getClass().getName());
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        try {
            return new Cliente(
                    rs.getString("rut"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono"),
                    rs.getString("correo"));
        } catch (ValidacionException e) {
            throw new SQLException("Datos de cliente inválidos en la base de datos: " + e.getMessage(), e);
        }
    }

    private ServicioEvento mapearServicio(ResultSet rs) throws SQLException {
        Cliente cliente = mapearCliente(rs);
        String codigo = rs.getString("codigo");
        String tipoServicio = rs.getString("tipo_servicio");
        String nombre = rs.getString("nombre");
        int cantidad = rs.getInt("cantidad");
        EstadoServicio estado = EstadoServicio.valueOf(rs.getString("estado"));

        try {
            if ("COFFEE_BREAK".equals(tipoServicio)) {
                int asistentes = rs.getInt("asistentes");
                String tipoCafe = rs.getString("tipo_cafe");
                String modalidadMontaje = rs.getString("modalidad_montaje");
                return new CoffeeBreak(codigo, nombre, cantidad, estado, cliente,
                        asistentes, tipoCafe, modalidadMontaje);
            }
            if ("CAJA_CATERING".equals(tipoServicio)) {
                String variedadSurtido = rs.getString("variedad_surtido");
                String tipoEmpaque = rs.getString("tipo_empaque");
                return new CajaCatering(codigo, nombre, cantidad, estado, cliente,
                        variedadSurtido, tipoEmpaque);
            }
            throw new SQLException("Valor desconocido en columna tipo_servicio: " + tipoServicio);
        } catch (ValidacionException e) {
            throw new SQLException("Datos de servicio inválidos en la base de datos: " + e.getMessage(), e);
        }
    }
}
