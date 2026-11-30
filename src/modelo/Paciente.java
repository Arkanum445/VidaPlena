/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.LocalDate;
/**
 *
 * @author edgar
 */
public class Paciente extends Persona {

    private int idPaciente;
    private LocalDate fechaNacimiento;
    private boolean activo;

    public Paciente() {
        super();
        this.activo = true;
    }

    public Paciente(int idPaciente, String tipoDocumento, String numeroDocumento, String nombres, String apellidoPaterno, String apellidoMaterno, String telefono, LocalDate fechaNacimiento, boolean activo) {
        super(tipoDocumento, numeroDocumento, nombres, apellidoPaterno, apellidoMaterno, telefono);
        this.setIdPaciente(idPaciente);
        this.setFechaNacimiento(fechaNacimiento);
        this.setActivo(activo);
    }

    public int getIdPaciente() {
        return this.idPaciente;
    }

    public void setIdPaciente(int idPaciente) {

        if (idPaciente <= 0) {
            throw new IllegalArgumentException("El ID del paciente debe ser mayor que cero.");
        }

        this.idPaciente = idPaciente;
    }

    public LocalDate getFechaNacimiento() {
        return this.fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {

        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
        }

        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public boolean isActivo() {
        return this.activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}

