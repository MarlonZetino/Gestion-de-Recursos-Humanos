package Conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;

public class Conexion {
    private Connection con;

    public Conexion() {
        String url = "jdbc:mysql://localhost:3306/db_rrhh?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Guatemala";
        String user = "root";
        String password = "Sistemas@2024";
        try {
            con = DriverManager.getConnection(url, user, password);
            System.out.println("Conexión exitosa desde la base de datos!");
        } catch (SQLException e) {
            
        }
    }

    public Connection getConexion() {
        return con;  // Devuelve la conexión
    }

    public void cerrarConexion() {
        if (con != null) {
            try {
                con.close();  // Cierra la conexión
                System.out.println("Conexión cerrada.");
            } catch (SQLException e) {
                System.out.println("Error: la conexión a la base de datos no se estableció." + e);
            }
        }
    }
    
    public static int buscarNuevoID() {
        int nuevoID = 0;
        String sql = "SELECT MAX(idEmpleado) AS max_id FROM Empleado";

        Conexion conexionDB = new Conexion();
        Connection con = conexionDB.getConexion(); 

        try {
            if (con != null) {
                PreparedStatement pstmt = con.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    nuevoID = rs.getInt("max_id") + 1;
                } else {
                    nuevoID = 1;
                }
            } else {
                System.out.println("Error: la conexión a la base de datos no se estableció.");
            }
        } catch (SQLException e) {
            System.out.println("Error: la conexión a la base de datos no se estableció." + e);
        } finally {
            conexionDB.cerrarConexion(); 
        }

        return nuevoID;
    }
    
    public static int buscarNuevoIdContrato() {
        int nuevoID = 0;
        String sql = "SELECT MAX(idContrato) AS max_id FROM Contrato";

        Conexion conexionDB = new Conexion();
        Connection con = conexionDB.getConexion(); 

        try {
            if (con != null) {
                PreparedStatement pstmt = con.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    nuevoID = rs.getInt("max_id") + 1;
                } else {
                    nuevoID = 1;  // Si no hay registros, el ID inicial es 1
                }
            } else {
                System.out.println("Error: la conexión a la base de datos no se estableció.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conexionDB.cerrarConexion();  // Llama a tu método para cerrar la conexión
        }

        return nuevoID;
    }

    public static void crearAccion(int idEmpleado, String tipoAccion, String detalleAccion) {
        String sql = "INSERT INTO acciones (idEmpleado, tipoAccion, detalleAccion, fechaAccion) VALUES (?, ?, ?, ?)";

        Conexion conexionDB = new Conexion();
        Connection con = conexionDB.getConexion();

        try {
            if (con != null) {
                Date fechaAccion = new Date();

                java.sql.Date sqlFecha = new java.sql.Date(fechaAccion.getTime());

                PreparedStatement pstmt = con.prepareStatement(sql);
                pstmt.setInt(1, idEmpleado);
                pstmt.setString(2, tipoAccion);
                pstmt.setString(3, detalleAccion);
                pstmt.setDate(4, sqlFecha);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Acción creada exitosamente.");
                } else {
                    System.out.println("No se pudo crear la acción.");
                }
            } else {
                System.out.println("Error: la conexión a la base de datos no se estableció.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conexionDB.cerrarConexion();
        }
    }
}
