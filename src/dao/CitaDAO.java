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
import modelo.Cita;
import modelo.Especialidad;
import modelo.Medico;
import modelo.Paciente;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import seguridad.SesionUsuario;

/**
 *
 * @author edgar
 */
public class CitaDAO {

    public List<Cita> listar() throws SQLException {
        List<Cita> citas = new ArrayList<>();

        String sql = "SELECT c.IdCita, c.Fecha, c.HoraInicio, "
                + "c.DuracionMinutos, c.Estado, c.Observaciones, "
                + "p.IdPaciente, p.TipoDocumento AS TipoDocPaciente, "
                + "p.NumeroDocumento AS DocPaciente, "
                + "p.Nombres AS NombresPaciente, "
                + "p.ApellidoPaterno AS PaternoPaciente, "
                + "p.ApellidoMaterno AS MaternoPaciente, "
                + "p.Telefono AS TelefonoPaciente, "
                + "p.FechaNacimiento, p.Activo AS PacienteActivo, "
                + "m.IdMedico, m.TipoDocumento AS TipoDocMedico, "
                + "m.NumeroDocumento AS DocMedico, "
                + "m.Nombres AS NombresMedico, "
                + "m.ApellidoPaterno AS PaternoMedico, "
                + "m.ApellidoMaterno AS MaternoMedico, "
                + "m.Telefono AS TelefonoMedico, "
                + "m.NumeroColegiatura, m.Activo AS MedicoActivo, "
                + "e.IdEspecialidad, e.Nombre AS NombreEspecialidad, "
                + "e.Descripcion, e.Activa "
                + "FROM dbo.Citas c "
                + "INNER JOIN dbo.Pacientes p ON c.IdPaciente = p.IdPaciente "
                + "INNER JOIN dbo.Medicos m ON c.IdMedico = m.IdMedico "
                + "INNER JOIN dbo.Especialidades e "
                + "ON m.IdEspecialidad = e.IdEspecialidad "
                + "ORDER BY c.Fecha DESC, c.HoraInicio DESC";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Paciente paciente = new Paciente(
                        rs.getInt("IdPaciente"),
                        rs.getString("TipoDocPaciente"),
                        rs.getString("DocPaciente"),
                        rs.getString("NombresPaciente"),
                        rs.getString("PaternoPaciente"),
                        rs.getString("MaternoPaciente"),
                        rs.getString("TelefonoPaciente"),
                        rs.getDate("FechaNacimiento").toLocalDate(),
                        rs.getBoolean("PacienteActivo"));

                Especialidad especialidad = new Especialidad(
                        rs.getInt("IdEspecialidad"),
                        rs.getString("NombreEspecialidad"),
                        rs.getString("Descripcion"),
                        rs.getBoolean("Activa"));

                Medico medico = new Medico(
                        rs.getInt("IdMedico"),
                        rs.getString("TipoDocMedico"),
                        rs.getString("DocMedico"),
                        rs.getString("NombresMedico"),
                        rs.getString("PaternoMedico"),
                        rs.getString("MaternoMedico"),
                        rs.getString("TelefonoMedico"),
                        rs.getString("NumeroColegiatura"),
                        rs.getBoolean("MedicoActivo"),
                        especialidad);

                Cita cita = Cita.desdeBD(
                        rs.getInt("IdCita"),
                        paciente,
                        medico,
                        rs.getDate("Fecha").toLocalDate(),
                        rs.getTime("HoraInicio").toLocalTime(),
                        rs.getInt("DuracionMinutos"),
                        Cita.Estado.valueOf(rs.getString("Estado")),
                        rs.getString("Observaciones"));

                citas.add(cita);
            }
        }

        return citas;
    }

    public void registrar(int idPaciente, int idMedico, LocalDate fecha, LocalTime hora, String observaciones) throws SQLException {
        this.guardar(0, idPaciente, idMedico, fecha, hora, observaciones);
    }

    public void reprogramar(int idCita, int idMedico, LocalDate fecha, LocalTime hora, String observaciones) throws SQLException {
        if (idCita <= 0) {
            throw new IllegalArgumentException("Selecciona una cita válida.");
        }
        this.guardar(idCita, 0, idMedico, fecha, hora, observaciones);
    }

    private void guardar(int idCita, int idPaciente, int idMedico, LocalDate fecha, LocalTime hora, String observaciones) throws SQLException {

        this.exigirSesion();

        if (idMedico <= 0 || fecha == null || hora == null || (idCita == 0 && idPaciente <= 0)) {
            throw new IllegalArgumentException("Selecciona paciente, médico, fecha y hora.");
        }

        if (!fecha.atTime(hora).isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha y hora deben ser futuras.");
        }

        String notas = this.limpiarObservaciones(observaciones);

        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            cn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            try {
                this.bloquearAgenda(cn);

                if (idCita > 0) {
                    String sql = "SELECT IdPaciente, Fecha, HoraInicio, Estado " + "FROM dbo.Citas WHERE IdCita=?";

                    try (PreparedStatement ps = cn.prepareStatement(sql)) {
                        ps.setInt(1, idCita);

                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new IllegalArgumentException("La cita ya no existe.");
                            }

                            if (!"PROGRAMADA".equals(rs.getString("Estado"))) {
                                throw new IllegalArgumentException("Solo se reprograman citas programadas.");
                            }

                            LocalDate fechaAnterior = rs.getDate("Fecha").toLocalDate();

                            LocalTime horaAnterior = rs.getTime("HoraInicio").toLocalTime();

                            if (!fechaAnterior.atTime(horaAnterior).isAfter(LocalDateTime.now())) {
                                throw new IllegalArgumentException("La cita ya comenzó.");
                            }

                            idPaciente = rs.getInt("IdPaciente");
                        }
                    }
                }

                this.validarPersonasActivas(cn, idPaciente, idMedico);

                int duracion = this.duracionTurno(cn, idMedico, fecha, hora);

                this.validarSinCruces(cn, idCita, idPaciente, idMedico, fecha, hora, duracion);

                String sql = idCita == 0
                        ? "INSERT INTO dbo.Citas "
                        + "(IdPaciente,IdMedico,Fecha,HoraInicio,"
                        + "DuracionMinutos,Estado,Observaciones) "
                        + "VALUES (?,?,?,?,?,'PROGRAMADA',?)"
                        : "UPDATE dbo.Citas SET IdMedico=?, Fecha=?, "
                        + "HoraInicio=?, DuracionMinutos=?, Observaciones=? "
                        + "WHERE IdCita=? AND Estado='PROGRAMADA'";

                try (PreparedStatement ps = cn.prepareStatement(sql)) {

                    if (idCita == 0) {
                        ps.setInt(1, idPaciente);
                        ps.setInt(2, idMedico);
                        ps.setDate(3, java.sql.Date.valueOf(fecha));
                        ps.setTime(4, java.sql.Time.valueOf(hora));
                        ps.setInt(5, duracion);
                        ps.setString(6, notas);
                    } else {
                        ps.setInt(1, idMedico);
                        ps.setDate(2, java.sql.Date.valueOf(fecha));
                        ps.setTime(3, java.sql.Time.valueOf(hora));
                        ps.setInt(4, duracion);
                        ps.setString(5, notas);
                        ps.setInt(6, idCita);
                    }

                    if (ps.executeUpdate() != 1) {
                        throw new IllegalArgumentException("No se pudo guardar la cita. Actualiza la agenda.");
                    }
                }

                cn.commit();

            } catch (SQLException | RuntimeException e) {
                cn.rollback();

                if (e instanceof SQLException) {
                    SQLException error = (SQLException) e;

                    if (error.getErrorCode() == 2601 || error.getErrorCode() == 2627) {
                        throw new SQLException("Ese turno ya está reservado.", error);
                    }
                }

                throw e;
            }
        }
    }

    public void cambiarEstado(int idCita, Cita.Estado estado) throws SQLException {

        this.exigirSesion();

        if (idCita <= 0 || estado == null || estado == Cita.Estado.PROGRAMADA) {
            throw new IllegalArgumentException("Selecciona una operación válida.");
        }

        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            cn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            try {
                this.bloquearAgenda(cn);

                String sql = "SELECT Fecha,HoraInicio,DuracionMinutos,Estado " + "FROM dbo.Citas WHERE IdCita=?";

                LocalDate fecha;
                LocalTime hora;
                int duracion;

                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setInt(1, idCita);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("La cita ya no existe.");
                        }

                        if (!"PROGRAMADA".equals(rs.getString("Estado"))) {
                            throw new IllegalArgumentException("La cita ya fue finalizada o cancelada.");
                        }

                        fecha = rs.getDate("Fecha").toLocalDate();
                        hora = rs.getTime("HoraInicio").toLocalTime();
                        duracion = rs.getInt("DuracionMinutos");
                    }
                }

                LocalDateTime inicio = fecha.atTime(hora);
                LocalDateTime ahora = LocalDateTime.now();

                if (estado == Cita.Estado.CANCELADA && !inicio.isAfter(ahora)) {
                    throw new IllegalArgumentException("No se puede cancelar una cita que ya comenzó.");
                }

                if (estado == Cita.Estado.ATENDIDA && inicio.isAfter(ahora)) {
                    throw new IllegalArgumentException("La atención todavía no ha comenzado.");
                }

                if (estado == Cita.Estado.NO_ASISTIO && inicio.plusMinutes(duracion).isAfter(ahora)) {
                    throw new IllegalArgumentException("Espera a que termine el horario de la cita.");
                }

                String actualizar = "UPDATE dbo.Citas SET Estado=?, " + "IdMedicoAtendio=CASE " + "WHEN ?='ATENDIDA' THEN IdMedico ELSE NULL END "
                        + "WHERE IdCita=? AND Estado='PROGRAMADA'";

                try (PreparedStatement ps = cn.prepareStatement(actualizar)) {
                    ps.setString(1, estado.name());
                    ps.setString(2, estado.name());
                    ps.setInt(3, idCita);

                    if (ps.executeUpdate() != 1) {
                        throw new IllegalArgumentException("La cita cambió. Actualiza la agenda.");
                    }
                }

                cn.commit();

            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    private void exigirSesion() {
        SesionUsuario usuario = SesionUsuario.getActual();

        if (usuario == null || !("Administrador".equalsIgnoreCase(usuario.getRol()) || "Recepcion".equalsIgnoreCase(usuario.getRol()))) {
            throw new SecurityException("No tienes permiso para gestionar citas.");
        }
    }

    private String limpiarObservaciones(String observaciones) {
        String texto = observaciones == null ? "" : observaciones.trim();

        if (texto.length() > 500) {
            throw new IllegalArgumentException("Las observaciones no pueden superar 500 caracteres.");
        }

        return texto.isEmpty() ? null : texto;
    }

    private void bloquearAgenda(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT_BIG(*) FROM dbo.HorariosAtencion "
                + "WITH (TABLOCKX,HOLDLOCK)")) {
            rs.next();
        }

        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT_BIG(*) FROM dbo.Citas " + "WITH (TABLOCKX,HOLDLOCK)")) {
            rs.next();
        }
    }

    private void validarPersonasActivas(Connection cn, int idPaciente, int idMedico) throws SQLException {

        String sql = "SELECT CASE WHEN EXISTS "
                + "(SELECT 1 FROM dbo.Pacientes "
                + "WHERE IdPaciente=? AND Activo=1) "
                + "AND EXISTS (SELECT 1 FROM dbo.Medicos m "
                + "JOIN dbo.Especialidades e "
                + "ON e.IdEspecialidad=m.IdEspecialidad "
                + "WHERE m.IdMedico=? AND m.Activo=1 AND e.Activa=1) "
                + "THEN 1 ELSE 0 END";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setInt(2, idMedico);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();

                if (rs.getInt(1) != 1) {
                    throw new IllegalArgumentException("El paciente o el médico está inactivo.");
                }
            }
        }
    }

    private int duracionTurno(Connection cn, int idMedico, LocalDate fecha, LocalTime hora) throws SQLException {

        String sql = "SELECT HoraInicio,HoraFin,DuracionConsultaMinutos " + "FROM dbo.HorariosAtencion "
                + "WHERE IdMedico=? AND DiaSemana=? AND Activo=1";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idMedico);
            ps.setInt(2, fecha.getDayOfWeek().getValue());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalTime desde = rs.getTime("HoraInicio").toLocalTime();

                    LocalTime hasta = rs.getTime("HoraFin").toLocalTime();

                    int duracion = rs.getInt("DuracionConsultaMinutos");
                    long avance = Duration.between(desde, hora).toMinutes();

                    if (duracion > 0 && avance >= 0 && avance % duracion == 0 && !hora.plusMinutes(duracion).isAfter(hasta)) {
                        return duracion;
                    }
                }
            }
        }

        throw new IllegalArgumentException("El médico no tiene ese turno dentro de un horario activo.");
    }

    private void validarSinCruces(Connection cn, int idExcluir,
            int idPaciente, int idMedico, LocalDate fecha,
            LocalTime hora, int duracion) throws SQLException {

        String sql = "SELECT TOP (1) IdCita FROM dbo.Citas " + "WHERE Fecha=? AND Estado<>'CANCELADA' " + "AND IdCita<>? AND (IdPaciente=? OR IdMedico=?) "
                + "AND HoraInicio<? " + "AND DATEDIFF(MINUTE,CAST('00:00' AS time),HoraInicio) " + "+DuracionMinutos>?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(fecha));
            ps.setInt(2, idExcluir);
            ps.setInt(3, idPaciente);
            ps.setInt(4, idMedico);
            ps.setTime(5, java.sql.Time.valueOf(hora.plusMinutes(duracion)));
            ps.setInt(6, hora.getHour() * 60 + hora.getMinute());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new IllegalArgumentException("El médico o el paciente ya tiene " + "una cita que se superpone.");
                }
            }
        }
    }

}
