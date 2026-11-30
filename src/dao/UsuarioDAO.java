/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.ConexionBD;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.mindrot.jbcrypt.BCrypt;
import seguridad.SesionUsuario;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author edgar
 */
public class UsuarioDAO {

    public boolean hayUsuarios() throws SQLException {
        String sql = "SELECT TOP (1) IdUsuario FROM dbo.Usuarios";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            return rs.next();
        }
    }

    public SesionUsuario autenticar(String nombre, char[] contrasena)
            throws SQLException {

        String sql = "SELECT u.IdUsuario, u.NombreUsuario, " + "u.ContrasenaHash, u.Activo, r.Nombre AS Rol "
                + "FROM dbo.Usuarios u " + "INNER JOIN dbo.Roles r ON u.IdRol = r.IdRol " + "WHERE u.NombreUsuario = ?";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombre.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("Activo")) {
                    return null;
                }

                String hash = rs.getString("ContrasenaHash");

                try {
                    if (hash == null || !BCrypt.checkpw(new String(contrasena), hash)) {
                        return null;
                    }
                } catch (IllegalArgumentException e) {
                    throw new SQLException("El hash almacenado no es válido.", e);
                }

                return new SesionUsuario(
                        rs.getInt("IdUsuario"),
                        rs.getString("NombreUsuario"),
                        rs.getString("Rol")
                );
            }
        }
    }

    public void crearAdministradorInicial(String nombre, char[] contrasena)
            throws SQLException {

        if (nombre == null || !nombre.matches("[a-zA-Z0-9._-]{4,40}")) {
            throw new IllegalArgumentException("El usuario debe tener entre 4 y 40 caracteres.");
        }

        if (contrasena == null || contrasena.length < 12
                || new String(contrasena).getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException( "La contraseña debe tener al menos 12 caracteres " + "y no superar 72 bytes UTF-8.");
        }

        String hash = BCrypt.hashpw(new String(contrasena), BCrypt.gensalt(12));

        try (Connection conexion = ConexionBD.getConexion()) {
            conexion.setAutoCommit(false);

            try {
                // Bloquea la tabla durante la creación inicial.
                String verificar = "SELECT TOP (1) IdUsuario " + "FROM dbo.Usuarios WITH (TABLOCKX, HOLDLOCK)";

                try (Statement st = conexion.createStatement(); ResultSet rs = st.executeQuery(verificar)) {

                    if (rs.next()) {
                        throw new IllegalStateException( "El sistema ya tiene usuarios registrados.");
                    }
                }

                int idRol;

                String buscarRol = "SELECT IdRol FROM dbo.Roles " + "WHERE Nombre = N'Administrador'";

                try (PreparedStatement ps = conexion.prepareStatement(buscarRol); ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("No existe el rol Administrador.");
                    }

                    idRol = rs.getInt("IdRol");
                }

                String insertar = "INSERT INTO dbo.Usuarios " + "(NombreUsuario, ContrasenaHash, IdRol, Activo) "
                        + "VALUES (?, ?, ?, 1)";

                try (PreparedStatement ps = conexion.prepareStatement(insertar)) {
                    ps.setString(1, nombre);
                    ps.setString(2, hash);
                    ps.setInt(3, idRol);
                    ps.executeUpdate();
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    public static class UsuarioResumen {

        private final int idUsuario;
        private final String nombreUsuario;
        private final String rol;
        private final boolean activo;

        public UsuarioResumen(int idUsuario, String nombreUsuario, String rol, boolean activo) {
            this.idUsuario = idUsuario;
            this.nombreUsuario = nombreUsuario;
            this.rol = rol;
            this.activo = activo;
        }

        public int getIdUsuario() {
            return this.idUsuario;
        }

        public String getNombreUsuario() {
            return this.nombreUsuario;
        }

        public String getRol() {
            return this.rol;
        }

        public boolean isActivo() {
            return this.activo;
        }
    }

    public List<UsuarioResumen> listar() throws SQLException {

        if (!SesionUsuario.esAdministrador()) {
            throw new SecurityException("Solo el administrador puede consultar usuarios.");
        }

        List<UsuarioResumen> usuarios = new ArrayList<>();

        String sql = "SELECT u.IdUsuario, u.NombreUsuario, " + "r.Nombre AS Rol, u.Activo "
                + "FROM dbo.Usuarios u " + "INNER JOIN dbo.Roles r ON u.IdRol = r.IdRol " + "ORDER BY u.NombreUsuario";

        try (Connection conexion = ConexionBD.getConexion(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                UsuarioResumen usuario = new UsuarioResumen(
                        rs.getInt("IdUsuario"),
                        rs.getString("NombreUsuario"),
                        rs.getString("Rol"),
                        rs.getBoolean("Activo")
                );

                usuarios.add(usuario);
            }
        }

        return usuarios;
    }

    public void registrar(String nombre, String rol, char[] contrasena) throws SQLException {

        this.exigirAdministrador();

        String usuario = this.validarNombre(nombre);
        String rolBD = this.validarRol(rol);
        String hash = this.generarHash(contrasena);

        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            cn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            try {
                this.bloquearUsuarios(cn);
                this.validarNombreDisponible(cn, usuario, 0);

                int idRol = this.obtenerIdRol(cn, rolBD);

                String sql = "INSERT INTO dbo.Usuarios " + "(NombreUsuario, ContrasenaHash, IdRol, Activo) " + "VALUES (?, ?, ?, 1)";

                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, usuario);
                    ps.setString(2, hash);
                    ps.setInt(3, idRol);
                    ps.executeUpdate();
                }

                cn.commit();

            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void actualizar(int idUsuario, String nombre, String rol) throws SQLException {

        this.exigirAdministrador();

        String usuario = this.validarNombre(nombre);
        String rolBD = this.validarRol(rol);

        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Selecciona un usuario válido.");
        }

        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            cn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            try {
                this.bloquearUsuarios(cn);

                UsuarioResumen anterior = this.buscarPorId(cn, idUsuario);

                if (anterior == null) {
                    throw new IllegalArgumentException("El usuario ya no existe.");
                }

                boolean esCuentaActual = anterior.getNombreUsuario().equalsIgnoreCase( SesionUsuario.getActual().getNombreUsuario());

                if (esCuentaActual && !"Administrador".equals(rolBD)) {
                    throw new IllegalArgumentException( "No puedes cambiar el rol de tu propia sesión.");
                }

                if (anterior.isActivo() && "Administrador".equalsIgnoreCase(anterior.getRol()) && !"Administrador".equals(rolBD)
                        && this.contarAdministradoresActivos(cn) <= 1) {

                    throw new IllegalArgumentException( "Debe existir al menos un administrador activo.");
                }

                this.validarNombreDisponible(cn, usuario, idUsuario);

                int idRol = this.obtenerIdRol(cn, rolBD);

                String sql = "UPDATE dbo.Usuarios " + "SET NombreUsuario=?, IdRol=? WHERE IdUsuario=?";

                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, usuario);
                    ps.setInt(2, idRol);
                    ps.setInt(3, idUsuario);
                    ps.executeUpdate();
                }

                cn.commit();

            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void cambiarEstado(int idUsuario, boolean activar)
            throws SQLException {

        this.exigirAdministrador();

        try (Connection cn = ConexionBD.getConexion()) {
            cn.setAutoCommit(false);
            cn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            try {
                this.bloquearUsuarios(cn);

                UsuarioResumen usuario = this.buscarPorId(cn, idUsuario);

                if (usuario == null) {
                    throw new IllegalArgumentException("El usuario ya no existe.");
                }

                if (usuario.isActivo() == activar) {
                    throw new IllegalArgumentException( "El usuario ya tiene ese estado.");
                }

                if (!activar) {
                    if (usuario.getNombreUsuario().equalsIgnoreCase( SesionUsuario.getActual().getNombreUsuario())) {

                        throw new IllegalArgumentException( "No puedes desactivar tu propia cuenta.");
                    }

                    if ("Administrador".equalsIgnoreCase(usuario.getRol()) && this.contarAdministradoresActivos(cn) <= 1) {

                        throw new IllegalArgumentException( "No puedes desactivar al último administrador.");
                    }
                }

                try (PreparedStatement ps = cn.prepareStatement( "UPDATE dbo.Usuarios SET Activo=? WHERE IdUsuario=?")) {

                    ps.setBoolean(1, activar);
                    ps.setInt(2, idUsuario);
                    ps.executeUpdate();
                }

                cn.commit();

            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void restablecerContrasena(int idUsuario, char[] contrasena) throws SQLException {

        this.exigirAdministrador();

        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Selecciona un usuario válido.");
        }

        String hash = this.generarHash(contrasena);

        String sql = "UPDATE dbo.Usuarios SET ContrasenaHash=? " + "WHERE IdUsuario=?";

        try (Connection cn = ConexionBD.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, hash);
            ps.setInt(2, idUsuario);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("El usuario ya no existe.");
            }
        }
    }

    private void exigirAdministrador() {
        if (!SesionUsuario.esAdministrador()) {
            throw new SecurityException( "Solo el administrador puede gestionar usuarios.");
        }
    }

    private String validarNombre(String nombre) {
        String usuario = nombre == null ? "" : nombre.trim();

        if (!usuario.matches("[a-zA-Z0-9._-]{4,40}")) {
            throw new IllegalArgumentException( "El usuario debe tener entre 4 y 40 caracteres, " + "sin espacios ni caracteres especiales.");
        }

        return usuario;
    }

    private String validarRol(String rol) {
        if ("Administrador".equalsIgnoreCase(rol)) {
            return "Administrador";
        }

        if ("Recepción".equalsIgnoreCase(rol) || "Recepcion".equalsIgnoreCase(rol)) {
            return "Recepcion";
        }

        throw new IllegalArgumentException("Selecciona un rol válido.");
    }

    private String generarHash(char[] contrasena) {
        if (contrasena == null || contrasena.length < 12) {
            throw new IllegalArgumentException( "La contraseña debe tener al menos 12 caracteres.");
        }

        String texto = new String(contrasena);

        if (texto.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException( "La contraseña no puede superar 72 bytes UTF-8.");
        }

        return org.mindrot.jbcrypt.BCrypt.hashpw(texto, org.mindrot.jbcrypt.BCrypt.gensalt(12));
    }

    private void bloquearUsuarios(Connection cn) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement( "SELECT COUNT_BIG(*) FROM dbo.Usuarios "
                + "WITH (TABLOCKX, HOLDLOCK)"); ResultSet rs = ps.executeQuery()) {

            rs.next();
        }
    }

    private int obtenerIdRol(Connection cn, String rol) throws SQLException {
        String sql = "SELECT IdRol FROM dbo.Roles WHERE Nombre=?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, rol);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("IdRol");
                }
            }
        }

        throw new SQLException("No existe el rol " + rol + " en SQL Server.");
    }

    private void validarNombreDisponible(Connection cn, String nombre, int idExcluir) throws SQLException {

        String sql = "SELECT TOP (1) 1 FROM dbo.Usuarios " + "WHERE LOWER(NombreUsuario)=LOWER(?) AND IdUsuario<>?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new IllegalArgumentException( "Ya existe una cuenta con ese nombre de usuario.");
                }
            }
        }
    }

    private UsuarioResumen buscarPorId(Connection cn, int id) throws SQLException {

        String sql = "SELECT u.IdUsuario, u.NombreUsuario, " + "r.Nombre AS Rol, u.Activo "  + "FROM dbo.Usuarios u "
                + "INNER JOIN dbo.Roles r ON u.IdRol=r.IdRol " + "WHERE u.IdUsuario=?";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UsuarioResumen(
                            rs.getInt("IdUsuario"),
                            rs.getString("NombreUsuario"),
                            rs.getString("Rol"),
                            rs.getBoolean("Activo"));
                }
            }
        }

        return null;
    }

    private int contarAdministradoresActivos(Connection cn)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM dbo.Usuarios u " + "INNER JOIN dbo.Roles r ON u.IdRol=r.IdRol "
                + "WHERE u.Activo=1 AND r.Nombre=N'Administrador'";

        try (PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

}
