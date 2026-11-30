/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import java.time.LocalDate;
import java.time.LocalTime;
/**
 *
 * @author edgar
 */
public class Cita {

    public enum Estado {
        PROGRAMADA, ATENDIDA, CANCELADA, NO_ASISTIO
    }

    private int idCita;
    private Paciente paciente;
    private Medico medico;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private int duracionMinutos;
    private Estado estado;
    private String observaciones;

    public Cita() {
        this.estado = Estado.PROGRAMADA;
    }

    public Cita(int idCita, Paciente paciente, Medico medico, LocalDate fecha, LocalTime horaInicio, int duracionMinutos, String observaciones) {
        this.setIdCita(idCita);
        this.setPaciente(paciente);
        this.setMedico(medico);
        this.setFecha(fecha);
        this.setHoraInicio(horaInicio);
        this.setDuracionMinutos(duracionMinutos);
        this.setObservaciones(observaciones);
        this.estado = Estado.PROGRAMADA;
    }

    public int getIdCita() {
        return this.idCita;
    }

    public void setIdCita(int idCita) {
        if (idCita <= 0) {
            throw new IllegalArgumentException("El ID de la cita debe ser mayor que cero.");
        }
        this.idCita = idCita;
    }

    public Paciente getPaciente() {
        return this.paciente;
    }

    public void setPaciente(Paciente paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException("Debe seleccionar un paciente.");
        }
        this.paciente = paciente;
    }

    public Medico getMedico() {
        return this.medico;
    }

    public void setMedico(Medico medico) {
        if (medico == null) {
            throw new IllegalArgumentException("Debe seleccionar un médico.");
        }
        this.medico = medico;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la cita es obligatoria.");
        }

        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("No se permiten fechas anteriores a hoy.");
        }
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return this.horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        if (horaInicio == null) {
            throw new IllegalArgumentException("La hora de la cita es obligatoria.");
        }
        if (this.fecha != null && this.fecha.equals(LocalDate.now()) && !horaInicio.isAfter(LocalTime.now())) {
            throw new IllegalArgumentException("La hora de la cita debe ser futura.");
        }
        this.horaInicio = horaInicio;
    }

    public int getDuracionMinutos() {
        return this.duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        if (duracionMinutos <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero.");
        }
        this.duracionMinutos = duracionMinutos;
    }

    public Estado getEstado() {
        return this.estado;
    }

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe seleccionar un estado válido.");
        }

        if (this.estado != null && this.estado != Estado.PROGRAMADA && this.estado != estado) {
            throw new IllegalArgumentException("No se puede modificar una cita finalizada.");
        }
        this.estado = estado;
    }

    public String getObservaciones() {
        return this.observaciones;
    }

    public void setObservaciones(String observaciones) {
        if (observaciones == null || observaciones.trim().isEmpty()) {
            this.observaciones = null;
            return;
        }

        this.observaciones = observaciones.trim();
    }

    // OBTENER HORA DE FINALIZACIÓN
    public LocalTime obtenerHoraFin() {
        if (this.horaInicio == null || this.duracionMinutos <= 0) {
            return null;
        }
        return this.horaInicio.plusMinutes(this.duracionMinutos);
    }

    // REPROGRAMAR CITA
    public void reprogramar(LocalDate fecha, LocalTime hora) {
        if (this.estado != Estado.PROGRAMADA) {
            throw new IllegalArgumentException("Solo se pueden reprogramar citas programadas.");
        }

        if (fecha == null || hora == null) {
            throw new IllegalArgumentException("Ingrese una fecha y hora válidas.");
        }
        if (fecha.isBefore(LocalDate.now()) || (fecha.equals(LocalDate.now()) && !hora.isAfter(LocalTime.now()))) {
            throw new IllegalArgumentException("La nueva fecha y hora deben ser futuras.");
        }
        this.setFecha(fecha);
        this.setHoraInicio(hora);
    }

    // CAMBIAR ESTADO DE LA CITA
    public void cambiarEstado(Estado estado) {
        this.setEstado(estado);
    }

    // RECONSTRUIR CITA DESDE SQL SERVER
    public static Cita desdeBD(int idCita, Paciente paciente,Medico medico, LocalDate fecha, LocalTime horaInicio,int duracionMinutos, 
            Estado estado, String observaciones) {

        Cita cita = new Cita();

        // Validar los datos generales
        cita.setIdCita(idCita);
        cita.setPaciente(paciente);
        cita.setMedico(medico);
        cita.setDuracionMinutos(duracionMinutos);
        cita.setObservaciones(observaciones);

        // Validar que existan fecha y hora
        if (fecha == null || horaInicio == null) {
            throw new IllegalArgumentException("La cita tiene una fecha u hora inválida.");
        }

        // Recuperar fecha y hora sin rechazar citas históricas
        cita.fecha = fecha;
        cita.horaInicio = horaInicio;

        // Recuperar el estado guardado
        cita.setEstado(estado);

        return cita;
    }

}
