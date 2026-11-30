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
import modelo.Paciente;

/**
 *
 * @author edgar
 */
public class PacienteDAO {

    public List<Paciente> listar() throws SQLException {
        List<Paciente> pacientes = new ArrayList<>();

        String sql = "SELECT IdPaciente, TipoDocumento, NumeroDocumento, " + "Nombres, ApellidoPaterno, ApellidoMaterno, Telefono, "
                + "FechaNacimiento, Activo FROM dbo.Pacientes " + "ORDER BY ApellidoPaterno, ApellidoMaterno, Nombres";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pacientes.add(new Paciente(
                        rs.getInt("IdPaciente"),
                        rs.getString("TipoDocumento"),
                        rs.getString("NumeroDocumento"),
                        rs.getString("Nombres"),
                        rs.getString("ApellidoPaterno"),
                        rs.getString("ApellidoMaterno"),
                        rs.getString("Telefono"),
                        rs.getDate("FechaNacimiento").toLocalDate(),
                        rs.getBoolean("Activo")));
            }
        }

        return pacientes;
    }

    public void insertar(Paciente paciente) throws SQLException {
        String sql = "INSERT INTO dbo.Pacientes " + "(TipoDocumento, NumeroDocumento, Nombres, ApellidoPaterno, "
                + "ApellidoMaterno, Telefono, FechaNacimiento, Activo) " + "VALUES (?, ?, ?, ?, ?, ?, ?, 1)";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            this.cargarParametros(ps, paciente);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw this.traducirError(e);
        }
    }

    public void actualizar(Paciente paciente) throws SQLException {
        if (paciente.getIdPaciente() <= 0) {
            throw new IllegalArgumentException("Selecciona un paciente válido.");
        }

        String sql = "UPDATE dbo.Pacientes SET TipoDocumento=?, NumeroDocumento=?, " + "Nombres=?, ApellidoPaterno=?, ApellidoMaterno=?, "
                + "Telefono=?, FechaNacimiento=? WHERE IdPaciente=?";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            this.cargarParametros(ps, paciente);
            ps.setInt(8, paciente.getIdPaciente());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("El paciente ya no existe.");
            }

        } catch (SQLException e) {
            throw this.traducirError(e);
        }
    }

    public void cambiarEstado(int idPaciente, boolean activo) throws SQLException {
        String sql = "UPDATE dbo.Pacientes SET Activo=? WHERE IdPaciente=?";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setBoolean(1, activo);
            ps.setInt(2, idPaciente);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("El paciente ya no existe.");
            }
        }
    }

    private void cargarParametros(PreparedStatement ps, Paciente paciente)
            throws SQLException {

        ps.setString(1, paciente.getTipoDocumento());
        ps.setString(2, paciente.getNumeroDocumento());
        ps.setString(3, paciente.getNombres());
        ps.setString(4, paciente.getApellidoPaterno());
        ps.setString(5, paciente.getApellidoMaterno());
        ps.setString(6, paciente.getTelefono());
        ps.setDate(7, java.sql.Date.valueOf(paciente.getFechaNacimiento()));
    }

    private SQLException traducirError(SQLException e) {
        if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
            return new SQLException("Ya existe un paciente con ese documento.", e);
        }
        return e;
    }
}
