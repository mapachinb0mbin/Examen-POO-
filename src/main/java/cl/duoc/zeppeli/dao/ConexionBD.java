package cl.duoc.zeppeli.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase utilitaria encargada de centralizar y gestionar la conexión JDBC
 * hacia la base de datos relacional MySQL {@code zeppeli_db}.
 */
public final class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/zeppeli_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    // Ajustar esta constante si la instancia local de MySQL tiene contraseña configurada.
    private static final String PASSWORD = "";

    private ConexionBD() {
        // Constructor privado para evitar instanciación de clase utilitaria.
    }

    /**
     * Obtiene una nueva conexión activa hacia {@code zeppeli_db}.
     *
     * @return instancia de {@link Connection} conectada a MySQL
     * @throws SQLException si ocurre un error al establecer la conexión
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Cierra de forma segura una conexión JDBC si se encuentra abierta.
     *
     * @param conn conexión a cerrar (puede ser {@code null})
     */
    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión JDBC: " + e.getMessage());
            }
        }
    }

    /**
     * Método temporal de verificación de conectividad con MySQL.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        try (Connection conn = obtenerConexion()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Conexión exitosa a la base de datos zeppeli_db.");
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al conectar con zeppeli_db: " + e.getMessage());
        }
    }
}
