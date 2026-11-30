/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author edgar
 */
public abstract class Persona {

    private String tipoDocumento;
    private String numeroDocumento;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String telefono;

    public Persona() {
    }

    public Persona(String tipoDocumento, String numeroDocumento, String nombres, String apellidoPaterno, String apellidoMaterno, String telefono) {
        this.setTipoDocumento(tipoDocumento);
        this.setNumeroDocumento(numeroDocumento);
        this.setNombres(nombres);
        this.setApellidoPaterno(apellidoPaterno);
        this.setApellidoMaterno(apellidoMaterno);
        this.setTelefono(telefono);
    }

    public String getTipoDocumento() {
        return this.tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {

        if (tipoDocumento == null || (!tipoDocumento.trim().equalsIgnoreCase("DNI") && !tipoDocumento.trim().equalsIgnoreCase("CE"))) {
            throw new IllegalArgumentException("Seleccione un tipo de documento válido: DNI o CE.");
        }

        String nuevoTipo = tipoDocumento.trim().toUpperCase();

        if (!nuevoTipo.equals(this.tipoDocumento)) {
            this.numeroDocumento = null;
        }

        this.tipoDocumento = nuevoTipo;
    }

    public String getNumeroDocumento() {
        return this.numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {

        if (this.tipoDocumento == null) {
            throw new IllegalArgumentException("Primero seleccione el tipo de documento.");
        }

        if (numeroDocumento == null) {
            throw new IllegalArgumentException("Ingrese el número de documento.");
        }

        String numero = numeroDocumento.trim();

        if (this.tipoDocumento.equals("DNI")) {

            if (!numero.matches("\\d{8}")) {
                throw new IllegalArgumentException("El DNI debe contener 8 dígitos numéricos.");
            }
        } else if (this.tipoDocumento.equals("CE")) {

            if (!numero.matches("\\d{9,11}")) {
                throw new IllegalArgumentException("El CE debe contener entre 9 y 11 dígitos numéricos.");
            }
        }
        this.numeroDocumento = numero;
    }

    public String getNombres() {
        return this.nombres;
    }

    public void setNombres(String nombres) {

        if (nombres == null || nombres.trim().isEmpty()) {
            throw new IllegalArgumentException("Los nombres son obligatorios.");
        }
        this.nombres = nombres.trim();
    }

    public String getApellidoPaterno() {
        return this.apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {

        if (apellidoPaterno == null || apellidoPaterno.trim().isEmpty()) {

            throw new IllegalArgumentException("El apellido paterno es obligatorio.");
        }

        this.apellidoPaterno = apellidoPaterno.trim();
    }

    public String getApellidoMaterno() {
        return this.apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {

        if (apellidoMaterno == null || apellidoMaterno.trim().isEmpty()) {

            throw new IllegalArgumentException("El apellido materno es obligatorio.");
        }
        this.apellidoMaterno = apellidoMaterno.trim();
    }

    public String getTelefono() {
        return this.telefono;
    }

    public void setTelefono(String telefono) {

        if (telefono == null || telefono.trim().isEmpty()) {
            this.telefono = null;
            return;
        }

        if (!telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe contener 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    // Obtener nombre completo
    public String getNombreCompleto() {
        return this.nombres + " " + this.apellidoPaterno + " " + this.apellidoMaterno;
    }
}
