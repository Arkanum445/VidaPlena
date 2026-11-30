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
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import modelo.Especialidad;
import modelo.HorarioAtencion;
import modelo.Medico;
import seguridad.SesionUsuario;

/**
 *
 * @author edgar
 */
public class HorarioDAO {

    public List<HorarioAtencion> listar() throws SQLException {
        List<HorarioAtencion> horarios = new ArrayList<>();

        String sql = "SELECT h.IdHorario, h.DiaSemana, h.HoraInicio, "
                + "h.HoraFin, h.DuracionConsultaMinutos, h.Activo AS HorarioActivo, "
                + "m.IdMedico, m.TipoDocumento, m.NumeroDocumento, "
                + "m.Nombres, m.ApellidoPaterno, m.ApellidoMaterno, "
                + "m.Telefono, m.NumeroColegiatura, m.Activo AS MedicoActivo, "
                + "e.IdEspecialidad, e.Nombre AS NombreEspecialidad, "
                + "e.Descripcion, e.Activa "
                + "FROM dbo.HorariosAtencion h "
                + "INNER JOIN dbo.Medicos m ON h.IdMedico = m.IdMedico "
                + "INNER JOIN dbo.Especialidades e "
                + "ON m.IdEspecialidad = e.IdEspecialidad "
                + "ORDER BY m.ApellidoPaterno, m.ApellidoMaterno, "
                + "m.Nombres, h.DiaSemana, h.HoraInicio";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Especialidad especialidad = new Especialidad(
                        rs.getInt("IdEspecialidad"),
                        rs.getString("NombreEspecialidad"),
                        rs.getString("Descripcion"),
                        rs.getBoolean("Activa")
                );

                Medico medico = new Medico(
                        rs.getInt("IdMedico"),
                        rs.getString("TipoDocumento"),
                        rs.getString("NumeroDocumento"),
                        rs.getString("Nombres"),
                        rs.getString("ApellidoPaterno"),
                        rs.getString("ApellidoMaterno"),
                        rs.getString("Telefono"),
                        rs.getString("NumeroColegiatura"),
                        rs.getBoolean("MedicoActivo"),
                        especialidad
                );

                HorarioAtencion horario = new HorarioAtencion(
                        rs.getInt("IdHorario"),
                        medico,
                        DayOfWeek.of(rs.getInt("DiaSemana")),
                        rs.getTime("HoraInicio").toLocalTime(),
                        rs.getTime("HoraFin").toLocalTime(),
                        rs.getInt("DuracionConsultaMinutos"),
                        rs.getBoolean("HorarioActivo")
                );

                horarios.add(horario);
            }
        }

        return horarios;
    }

    public void insertar(HorarioAtencion horario) throws SQLException {
        this.exigirAdministrador();
        this.validar(horario);

        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            cn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            try {
                this.bloquearHorarios(cn);
                this.validarMedicoActivo(cn, horario.getMedico().getIdMedico());

                if (this.hayCruce(cn, horario, 0)) {
                    throw new IllegalArgumentException("El médico ya tiene un horario superpuesto en ese día.");
                }

                String sql = "INSERT INTO dbo.HorariosAtencion " + "(IdMedico,DiaSemana,HoraInicio,HoraFin," + "DuracionConsultaMinutos,Activo) "
                        + "VALUES (?,?,?,?,?,1)";

                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    this.parametros(ps, horario);
                    ps.executeUpdate();
                }

                cn.commit();

            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void actualizar(HorarioAtencion horario) throws SQLException {
        this.exigirAdministrador();
        this.validar(horario);

        if (horario.getIdHorario() <= 0) {
            throw new IllegalArgumentException("Selecciona un horario válido.");
        }

        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            cn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            try {
                this.bloquearHorarios(cn);

                int medicoAnterior;
                int diaAnterior;
                java.time.LocalTime inicioAnterior;
                java.time.LocalTime finAnterior;
                int duracionAnterior;
                boolean activoAnterior;

                String consulta = "SELECT IdMedico,DiaSemana,HoraInicio," + "HoraFin,DuracionConsultaMinutos,Activo "
                        + "FROM dbo.HorariosAtencion WHERE IdHorario=?";

                try (PreparedStatement ps = cn.prepareStatement(consulta)) {
                    ps.setInt(1, horario.getIdHorario());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("El horario ya no existe.");
                        }

                        medicoAnterior = rs.getInt("IdMedico");
                        diaAnterior = rs.getInt("DiaSemana");
                        inicioAnterior = rs.getTime("HoraInicio").toLocalTime();
                        finAnterior = rs.getTime("HoraFin").toLocalTime();
                        duracionAnterior = rs.getInt("DuracionConsultaMinutos");
                        activoAnterior = rs.getBoolean("Activo");
                    }
                }

                boolean cambio = medicoAnterior != horario.getMedico().getIdMedico() || diaAnterior != horario.getDiaSemana().getValue()
                        || !inicioAnterior.equals(horario.getHoraInicio()) || !finAnterior.equals(horario.getHoraFin())
                        || duracionAnterior != horario.getDuracionConsultaMinutos();

                if (activoAnterior && cambio && this.tieneCitasFuturas(cn, medicoAnterior, diaAnterior,inicioAnterior, finAnterior)) {
                    throw new IllegalArgumentException("El horario tiene citas futuras. " + "Reprográmalas o cancélalas antes de editarlo.");
                }

                this.validarMedicoActivo(cn, horario.getMedico().getIdMedico());

                if (activoAnterior && this.hayCruce(cn, horario, horario.getIdHorario())) {

                    throw new IllegalArgumentException( "El nuevo horario se superpone con otro turno activo.");
                }

                String sql = "UPDATE dbo.HorariosAtencion " + "SET IdMedico=?,DiaSemana=?,HoraInicio=?,HoraFin=?,"
                        + "DuracionConsultaMinutos=? WHERE IdHorario=?";

                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    this.parametros(ps, horario);
                    ps.setInt(6, horario.getIdHorario());
                    ps.executeUpdate();
                }

                cn.commit();

            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void cambiarEstado(int idHorario, boolean activar)
            throws SQLException {

        this.exigirAdministrador();

        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            cn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            try {
                this.bloquearHorarios(cn);

                int medico;
                int dia;
                java.time.LocalTime inicio;
                java.time.LocalTime fin;
                int duracion;
                boolean activo;

                String sql = "SELECT IdMedico,DiaSemana,HoraInicio,HoraFin,"  + "DuracionConsultaMinutos,Activo "
                        + "FROM dbo.HorariosAtencion WHERE IdHorario=?";

                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setInt(1, idHorario);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("El horario ya no existe.");
                        }

                        medico = rs.getInt("IdMedico");
                        dia = rs.getInt("DiaSemana");
                        inicio = rs.getTime("HoraInicio").toLocalTime();
                        fin = rs.getTime("HoraFin").toLocalTime();
                        duracion = rs.getInt("DuracionConsultaMinutos");
                        activo = rs.getBoolean("Activo");
                    }
                }

                if (activo == activar) {
                    throw new IllegalArgumentException("El estado cambió. Actualiza la tabla.");
                }

                if (activar) {
                    this.validarMedicoActivo(cn, medico);

                    HorarioAtencion candidato = new HorarioAtencion();
                    Medico medicoCandidato = new Medico();

                    medicoCandidato.setIdMedico(medico);
                    candidato.setMedico(medicoCandidato);
                    candidato.setDiaSemana(java.time.DayOfWeek.of(dia));
                    candidato.setHoraInicio(inicio);
                    candidato.setHoraFin(fin);
                    candidato.setDuracionConsultaMinutos(duracion);

                    if (this.hayCruce(cn, candidato, idHorario)) {
                        throw new IllegalArgumentException(
                                "No se puede activar: se cruza con otro horario.");
                    }

                } else if (this.tieneCitasFuturas(
                        cn, medico, dia, inicio, fin)) {

                    throw new IllegalArgumentException( "Hay citas futuras en este horario. " + "Reprográmalas o cancélalas primero.");
                }

                try (PreparedStatement ps = cn.prepareStatement( "UPDATE dbo.HorariosAtencion SET Activo=? " + "WHERE IdHorario=?")) {

                    ps.setBoolean(1, activar);
                    ps.setInt(2, idHorario);
                    ps.executeUpdate();
                }

                cn.commit();

            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    private void exigirAdministrador() {
        if (!SesionUsuario.esAdministrador()) {
            throw new SecurityException(
                    "Solo el administrador puede gestionar horarios.");
        }
    }

    private void validar(HorarioAtencion horario) {
        if (horario == null || horario.getMedico() == null || horario.getMedico().getIdMedico() <= 0 || horario.getDiaSemana() == null
                || horario.getHoraInicio() == null || horario.getHoraFin() == null || !horario.getHoraInicio().isBefore(horario.getHoraFin())) {

            throw new IllegalArgumentException("Completa correctamente los datos del horario.");
        }

        long minutos = java.time.Duration.between(horario.getHoraInicio(), horario.getHoraFin()).toMinutes();

        if (horario.getDuracionConsultaMinutos() <= 0 || horario.getDuracionConsultaMinutos() > minutos) {

            throw new IllegalArgumentException( "La duración no es válida para ese turno.");
        }
    }

    private void bloquearHorarios(Connection cn) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT COUNT_BIG(*) FROM dbo.HorariosAtencion "
                + "WITH (TABLOCKX,HOLDLOCK)"); ResultSet rs = ps.executeQuery()) {

            rs.next();
        }
    }

    private void validarMedicoActivo(Connection cn, int idMedico)
            throws SQLException {

        String sql = "SELECT TOP (1) 1 FROM dbo.Medicos m " + "JOIN dbo.Especialidades e " + "ON e.IdEspecialidad=m.IdEspecialidad "
                + "WHERE m.IdMedico=? AND m.Activo=1 AND e.Activa=1";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idMedico);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException( "Selecciona un médico y especialidad activos.");
                }
            }
        }
    }

    private boolean hayCruce(Connection cn, HorarioAtencion horario, int idExcluir) throws SQLException {

        String sql = "SELECT TOP (1) 1 FROM dbo.HorariosAtencion " + "WHERE IdMedico=? AND DiaSemana=? AND Activo=1 "
                + "AND HoraInicio<? AND HoraFin>? AND IdHorario<>?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, horario.getMedico().getIdMedico());
            ps.setInt(2, horario.getDiaSemana().getValue());
            ps.setTime(3, java.sql.Time.valueOf(horario.getHoraFin()));
            ps.setTime(4, java.sql.Time.valueOf(horario.getHoraInicio()));
            ps.setInt(5, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean tieneCitasFuturas(Connection cn, int medico, int dia,
            java.time.LocalTime inicio, java.time.LocalTime fin)
            throws SQLException {

        String sql = "SELECT TOP (1) 1 FROM dbo.Citas "
                + "WITH (UPDLOCK,HOLDLOCK) "
                + "WHERE IdMedico=? AND Estado='PROGRAMADA' "
                + "AND (Fecha>CAST(GETDATE() AS date) "
                + "OR (Fecha=CAST(GETDATE() AS date) "
                + "AND HoraInicio>=CAST(GETDATE() AS time))) "
                + "AND ((DATEDIFF(DAY,'19000101',Fecha)%7+7)%7)+1=? "
                + "AND HoraInicio<? "
                + "AND DATEDIFF(MINUTE,CAST('00:00' AS time),HoraInicio) "
                + "+DuracionMinutos>"
                + "DATEDIFF(MINUTE,CAST('00:00' AS time),CAST(? AS time))";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, medico);
            ps.setInt(2, dia);
            ps.setTime(3, java.sql.Time.valueOf(fin));
            ps.setTime(4, java.sql.Time.valueOf(inicio));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void parametros(PreparedStatement ps, HorarioAtencion horario) throws SQLException {

        ps.setInt(1, horario.getMedico().getIdMedico());
        ps.setInt(2, horario.getDiaSemana().getValue());
        ps.setTime(3, java.sql.Time.valueOf(horario.getHoraInicio()));
        ps.setTime(4, java.sql.Time.valueOf(horario.getHoraFin()));
        ps.setInt(5, horario.getDuracionConsultaMinutos());
    }

}
