package com.example.demo.db;

import com.example.demo.exception.RepuestoException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionDB {

    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/XEPDB1";
    private static final String USUARIO = "taller";
    private static final String CLAVE = "taller123";

    private ConexionDB() {
    }

    public static Connection getConnection() throws RepuestoException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new RepuestoException("No se pudo conectar a la base de datos: " + e.getMessage(), e);
        }
    }
}
