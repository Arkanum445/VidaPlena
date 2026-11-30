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
import modelo.Medico;
import seguridad.SesionUsuario;

/**
 *
 * @author edgar
 */
public class MedicoDAO {

    public List<Medico> listar() throws SQLException {
        List<Medico> medicos = new ArrayList<>();

        String sql = "SELECT m.IdMedico, m.TipoDocumento, m.NumeroDocumento, "
                + "m.Nombres, m.ApellidoPaterno, m.ApellidoMaterno, "
                + "m.Telefono, m.NumeroColegiatura, m.Activo, "
                + "e.IdEspecialidad, e.Nombre AS NombreEspecialidad, "
                + "e.Descripcion, e.Activa "
                + "FROM dbo.Medicos m "
                + "INNER JOIN dbo.Especialidades e "
                + "ON m.IdEspecialidad = e.IdEspecialidad "
                + "ORDER BY m.ApellidoPaterno, m.ApellidoMaterno, m.Nombres";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Especialidad especialidad = new Especialidad(
                        rs.getInt("IdEspecialidad"),
                        rs.getString("NombreEspecialidad"),
                        rs.getString("Descripcion"),
                        rs.getBoolean("Activa"));

                medicos.add(new Medico(
                        rs.getInt("IdMedico"),
                        rs.getString("TipoDocumento"),
                        rs.getString("NumeroDocumento"),
                        rs.getString("Nombres"),
                        rs.getString("ApellidoPaterno"),
                        rs.getString("ApellidoMaterno"),
                        rs.getString("Telefono"),
                        rs.getString("NumeroColegiatura"),
                        rs.getBoolean("Activo"),
                        especialidad));
            }
        }

        return medicos;
    }

    public void insertar(Medico medico) throws SQLException {
        this.validarDatos(medico);

        String sql = "INSERT INTO dbo.Medicos "
                + "(TipoDocumento, NumeroDocumento, Nombres, "
                + "ApellidoPaterno, ApellidoMaterno, Telefono, "
                + "NumeroColegiatura, IdEspecialidad, Activo) "
                + "SELECT ?, ?, ?, ?, ?, ?, ?, ?, 1 "
                + "FROM dbo.Especialidades "
                + "WHERE IdEspecialidad = ? AND Activa = 1";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            this.cargarParametros(ps, medico);
            ps.setInt(9, medico.getEspecialidad().getIdEspecialidad());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("La especialidad seleccionada no está activa.");
            }

        } catch (SQLException e) {
            throw this.traducirError(e);
        }
    }

    public void actualizar(Medico medico) throws SQLException {
        this.validarDatos(medico);

        if (medico.getIdMedico() <= 0) {
            throw new IllegalArgumentException("Selecciona un médico válido.");
        }

        String sql = "UPDATE m SET "
                + "TipoDocumento=?, NumeroDocumento=?, Nombres=?, "
                + "ApellidoPaterno=?, ApellidoMaterno=?, Telefono=?, "
                + "NumeroColegiatura=?, IdEspecialidad=? "
                + "FROM dbo.Medicos m "
                + "WHERE m.IdMedico=? "
                + "AND EXISTS (SELECT 1 FROM dbo.Especialidades e "
                + "WHERE e.IdEspecialidad=? AND e.Activa=1) "
                + "AND (m.IdEspecialidad=? OR NOT EXISTS ("
                + "SELECT 1 FROM dbo.Citas c "
                + "WHERE c.IdMedico=m.IdMedico AND c.Estado='PROGRAMADA' "
                + "AND (c.Fecha > CAST(GETDATE() AS date) "
                + "OR (c.Fecha = CAST(GETDATE() AS date) "
                + "AND c.HoraInicio >= CAST(GETDATE() AS time)))))";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            this.cargarParametros(ps, medico);
            ps.setInt(9, medico.getIdMedico());
            ps.setInt(10, medico.getEspecialidad().getIdEspecialidad());
            ps.setInt(11, medico.getEspecialidad().getIdEspecialidad());

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo actualizar el médico. Comprueba que exista, "
                        + "que la especialidad esté activa y que no intentes "
                        + "cambiarla teniendo citas futuras programadas.");
            }

        } catch (SQLException e) {
            throw this.traducirError(e);
        }
    }

    public void cambiarEstado(int idMedico, boolean activar)
            throws SQLException {

        this.exigirAdministrador();

        String sql;

        if (activar) {
            sql = "UPDATE m SET Activo=1 "
                    + "FROM dbo.Medicos m "
                    + "INNER JOIN dbo.Especialidades e "
                    + "ON e.IdEspecialidad=m.IdEspecialidad "
                    + "WHERE m.IdMedico=? AND m.Activo=0 AND e.Activa=1";
        } else {
            sql = "UPDATE dbo.Medicos SET Activo=0 "
                    + "WHERE IdMedico=? AND Activo=1 "
                    + "AND NOT EXISTS ("
                    + "SELECT 1 FROM dbo.Citas c "
                    + "WHERE c.IdMedico=? AND c.Estado='PROGRAMADA' "
                    + "AND (c.Fecha > CAST(GETDATE() AS date) "
                    + "OR (c.Fecha = CAST(GETDATE() AS date) "
                    + "AND c.HoraInicio >= CAST(GETDATE() AS time))))";
        }

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idMedico);

            if (!activar) {
                ps.setInt(2, idMedico);
            }

            if (ps.executeUpdate() != 1) {
                throw new SQLException(activar
                        ? "No se pudo activar. Comprueba que la especialidad esté activa."
                        : "No se pudo desactivar. El médico podría tener citas futuras programadas.");
            }
        }
    }

    private void cargarParametros(PreparedStatement ps, Medico medico)
            throws SQLException {

        ps.setString(1, medico.getTipoDocumento());
        ps.setString(2, medico.getNumeroDocumento());
        ps.setString(3, medico.getNombres());
        ps.setString(4, medico.getApellidoPaterno());
        ps.setString(5, medico.getApellidoMaterno());
        ps.setString(6, medico.getTelefono());
        ps.setString(7, medico.getNumeroColegiatura());
        ps.setInt(8, medico.getEspecialidad().getIdEspecialidad());
    }

    private void validarDatos(Medico medico) {
        this.exigirAdministrador();

        if (medico == null || medico.getEspecialidad() == null
                || !medico.getEspecialidad().isActiva()) {
            throw new IllegalArgumentException(
                    "Selecciona una especialidad activa.");
        }

        if (medico.getNombres().length() > 100
                || medico.getApellidoPaterno().length() > 60
                || medico.getApellidoMaterno().length() > 60) {
            throw new IllegalArgumentException(
                    "Los nombres o apellidos superan la longitud permitida.");
        }

        if (medico.getNumeroColegiatura().length() > 30) {
            throw new IllegalArgumentException(
                    "La colegiatura no puede superar 30 caracteres.");
        }
    }

    private void exigirAdministrador() {
        if (!SesionUsuario.esAdministrador()) {
            throw new SecurityException(
                    "Solo el administrador puede administrar médicos.");
        }
    }

    private SQLException traducirError(SQLException e) {
        if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
            return new SQLException(
                    "El documento o número de colegiatura ya está registrado.", e);
        }

        return e;
    }
}
