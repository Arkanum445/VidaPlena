/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author edgar
 */
public class Medico extends Persona {

    private int idMedico;
    private String numeroColegiatura;
    private boolean activo;
    private Especialidad especialidad;

    public Medico() {
        super();
        this.activo = true;
    }

    public Medico(int idMedico, String tipoDocumento, String numeroDocumento, String nombres, String apellidoPaterno, String apellidoMaterno, String telefono, String numeroColegiatura, boolean activo, Especialidad especialidad) {
        super(tipoDocumento, numeroDocumento, nombres, apellidoPaterno, apellidoMaterno, telefono);
        this.setIdMedico(idMedico);
        this.setNumeroColegiatura(numeroColegiatura);
        this.setActivo(activo);
        this.setEspecialidad(especialidad);
    }

    public int getIdMedico() {
        return this.idMedico;
    }

    public void setIdMedico(int idMedico) {

        if (idMedico <= 0) {
            throw new IllegalArgumentException("El ID del médico debe ser mayor que cero.");
        }
        this.idMedico = idMedico;
    }

    public String getNumeroColegiatura() {
        return this.numeroColegiatura;
    }

    public void setNumeroColegiatura(String numeroColegiatura) {

        if (numeroColegiatura == null || numeroColegiatura.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de colegiatura es obligatorio.");
        }
        this.numeroColegiatura = numeroColegiatura.trim();
    }

    public boolean isActivo() {
        return this.activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Especialidad getEspecialidad() {
        return this.especialidad;
    }

    public void setEspecialidad(Especialidad especialidad) {

        if (especialidad == null) {
            throw new IllegalArgumentException("Debe seleccionar una especialidad.");
        }
        
        this.especialidad = especialidad;
    }
}
