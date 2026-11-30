/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Especialidad;
import seguridad.SesionUsuario;

/**
 *
 * @author edgar
 */
public class EspecialidadDAO {

    public List<Especialidad> listar() throws SQLException {
        List<Especialidad> especialidades = new ArrayList<>();

        String sql = "SELECT IdEspecialidad, Nombre, Descripcion, Activa " + "FROM dbo.Especialidades ORDER BY Nombre";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                especialidades.add(new Especialidad(
                        rs.getInt("IdEspecialidad"),
                        rs.getString("Nombre"),
                        rs.getString("Descripcion"),
                        rs.getBoolean("Activa")));
            }
        }

        return especialidades;
    }

    public void insertar(Especialidad especialidad) throws SQLException {
        this.validarOperacion(especialidad);

        String sql = "INSERT INTO dbo.Especialidades " + "(Nombre, Descripcion, Activa) VALUES (?, ?, 1)";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, especialidad.getNombre());
            ps.setString(2, especialidad.getDescripcion());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw this.traducirError(e);
        }
    }

    public void actualizar(Especialidad especialidad) throws SQLException {
        this.validarOperacion(especialidad);

        if (especialidad.getIdEspecialidad() <= 0) {
            throw new IllegalArgumentException("La especialidad no es válida.");
        }

        String sql = "UPDATE dbo.Especialidades " + "SET Nombre = ?, Descripcion = ? WHERE IdEspecialidad = ?";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, especialidad.getNombre());
            ps.setString(2, especialidad.getDescripcion());
            ps.setInt(3, especialidad.getIdEspecialidad());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("La especialidad ya no existe.");
            }

        } catch (SQLException e) {
            throw this.traducirError(e);
        }
    }

    public void cambiarEstado(int idEspecialidad, boolean activa)
            throws SQLException {

        if (!SesionUsuario.esAdministrador()) {
            throw new SecurityException("Solo el administrador puede cambiar el estado.");
        }

        String sql = "UPDATE dbo.Especialidades SET Activa = ? " + "WHERE IdEspecialidad = ? AND Activa <> ?";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setBoolean(1, activa);
            ps.setInt(2, idEspecialidad);
            ps.setBoolean(3, activa);

            if (ps.executeUpdate() == 0) {
                throw new SQLException( "No se pudo cambiar el estado. Actualiza la tabla.");
            }
        }
    }

    private void validarOperacion(Especialidad especialidad) {
        if (!SesionUsuario.esAdministrador()) {
            throw new SecurityException("Solo el administrador puede administrar especialidades.");
        }

        if (especialidad == null || especialidad.getNombre() == null || especialidad.getNombre().isBlank()) {
            throw new IllegalArgumentException("Ingresa el nombre de la especialidad.");
        }

        if (especialidad.getNombre().length() > 80) {
            throw new IllegalArgumentException("El nombre no puede superar 80 caracteres.");
        }

        if (especialidad.getDescripcion() != null && especialidad.getDescripcion().length() > 200) {
            throw new IllegalArgumentException("La descripción no puede superar 200 caracteres.");
        }
    }

    private SQLException traducirError(SQLException e) {
        if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
            return new SQLException("Ya existe una especialidad con ese nombre.", e);
        }

        return e;
    }
}
