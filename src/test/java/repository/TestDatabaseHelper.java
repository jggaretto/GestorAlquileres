package repository;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public final class TestDatabaseHelper {

    public static final String H2_URL = "jdbc:h2:mem:proyecto_abm_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE";
    public static final String H2_USER = "sa";
    public static final String H2_PASS = "";

    private TestDatabaseHelper() {}

    public static void inicializarBaseEnMemoria() {
        Conexion.configurar(H2_URL, H2_USER, H2_PASS);
        try {
            String scriptCompleto = Files.readString(Path.of("db", "proyecto_abm.sql"), StandardCharsets.UTF_8);
            StringBuilder limpio = new StringBuilder();
            for (String linea : scriptCompleto.split("\\R")) {
                String recortada = linea.trim();
                if (recortada.isEmpty() || recortada.startsWith("--")) {
                    continue;
                }
                limpio.append(linea).append('\n');
            }

            try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASS);
                 Statement st = conn.createStatement()) {
                for (String sentencia : limpio.toString().split(";")) {
                    String sql = sentencia.trim();
                    if (sql.isEmpty()) {
                        continue;
                    }
                    String upper = sql.toUpperCase();
                    if (upper.startsWith("CREATE DATABASE") || upper.startsWith("USE ")) {
                        continue;
                    }
                    st.execute(sql);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo inicializar la base H2 de pruebas", e);
        }
    }

    public static void simularFalloDeConexion() {
        Conexion.configurar("jdbc:invalid-driver://sin-conexion", "nadie", "error");
    }
}
