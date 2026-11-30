/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author edgar
 */
public final class ConexionBD {

    private static final String URL = "jdbc:sqlserver://localhost:1433;"
        + "databaseName=SistemaCitMedicasDB;"
        + "encrypt=true;"
        + "trustServerCertificate=true;"
        + "sendTimeAsDatetime=false;"
        + "loginTimeout=5;";

    private static final String USUARIO = "svc_citasmedicas";

    private ConexionBD() {
    }

    public static Connection getConexion() throws SQLException {
        String clave = System.getenv("SISTEMA_SQL_PASSWORD");

        if (clave == null || clave.isBlank()) {
            throw new SQLException(
                    "Configura la variable SISTEMA_SQL_PASSWORD antes de conectar.");
        }

        return DriverManager.getConnection(URL, USUARIO, clave);
    }
}
