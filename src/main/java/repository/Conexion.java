package repository;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {

    private static final String DEFAULT_URL  = "jdbc:mysql://localhost:3306/proyecto_abm";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = "root123";

    private static String url  = DEFAULT_URL;
    private static String user = DEFAULT_USER;
    private static String pass = DEFAULT_PASS;

    public static void configurar(String nuevaUrl, String nuevoUser, String nuevoPass) {
        url  = nuevaUrl;
        user = nuevoUser;
        pass = nuevoPass;
    }

    public static void restaurarConfiguracion() {
        url  = DEFAULT_URL;
        user = DEFAULT_USER;
        pass = DEFAULT_PASS;
    }

    // Devuelve una conexión nueva cada vez que se llama
    public static Connection getConexion() {
        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            System.out.println("Error al conectar: " + e.getMessage());
            return null;
        }
    }
}