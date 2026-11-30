/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package seguridad;

/**
 *
 * @author edgar
 */
public final class SesionUsuario {

    private static SesionUsuario actual;

    private final int idUsuario;
    private final String nombreUsuario;
    private final String rol;

    public SesionUsuario(int idUsuario, String nombreUsuario, String rol) {
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.rol = rol;
    }

    public static void iniciar(SesionUsuario usuario) {
        actual = usuario;
    }

    public static SesionUsuario getActual() {
        return actual;
    }

    public static boolean esAdministrador() {
        return actual != null && "Administrador".equalsIgnoreCase(actual.rol);
    }

    public static void cerrar() {
        actual = null;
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
}
