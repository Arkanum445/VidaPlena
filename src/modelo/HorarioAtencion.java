/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
/**
 *
 * @author edgar
 */
public class HorarioAtencion {

    private int idHorario;
    private Medico medico;
    private DayOfWeek diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int duracionConsultaMinutos;
    private boolean activo;

    public HorarioAtencion() {
        this.activo = true;
    }

    public HorarioAtencion(int idHorario, Medico medico, DayOfWeek diaSemana, LocalTime horaInicio, LocalTime horaFin, int duracionConsultaMinutos, boolean activo) {
        this.setIdHorario(idHorario);
        this.setMedico(medico);
        this.setDiaSemana(diaSemana);
        this.setHoraInicio(horaInicio);
        this.setHoraFin(horaFin);
        this.setDuracionConsultaMinutos(duracionConsultaMinutos);
        this.setActivo(activo);
    }

    public int getIdHorario() {
        return this.idHorario;
    }

    public void setIdHorario(int idHorario) {
        if (idHorario <= 0) {
            throw new IllegalArgumentException("El ID del horario debe ser mayor que cero.");
        }
        this.idHorario = idHorario;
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

    public DayOfWeek getDiaSemana() {
        return this.diaSemana;
    }

    public void setDiaSemana(DayOfWeek diaSemana) {
        if (diaSemana == null) {
            throw new IllegalArgumentException("Debe seleccionar un día de atención.");
        }
        this.diaSemana = diaSemana;
    }

    public LocalTime getHoraInicio() {
        return this.horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        if (horaInicio == null) {
            throw new IllegalArgumentException("La hora de inicio es obligatoria.");
        }

        if (this.horaFin != null && !horaInicio.isBefore(this.horaFin)) {
            throw new IllegalArgumentException("La hora de inicio debe ser menor que la hora final.");
        }
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return this.horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        if (horaFin == null) {
            throw new IllegalArgumentException("La hora de finalización es obligatoria.");
        }

        if (this.horaInicio == null || !horaFin.isAfter(this.horaInicio)) {
            throw new IllegalArgumentException("La hora final debe ser mayor que la hora de inicio.");
        }
        this.horaFin = horaFin;
    }

    public int getDuracionConsultaMinutos() {
        return this.duracionConsultaMinutos;
    }

    public void setDuracionConsultaMinutos(int duracionConsultaMinutos) {
        if (duracionConsultaMinutos <= 0) {
            throw new IllegalArgumentException("La duración de la consulta debe ser mayor que cero.");
        }

        if (this.horaInicio != null && this.horaFin != null && duracionConsultaMinutos > Duration.between(this.horaInicio, this.horaFin).toMinutes()) {
            throw new IllegalArgumentException("La duración no puede superar el horario de atención.");
        }
        this.duracionConsultaMinutos = duracionConsultaMinutos;
    }

    public boolean isActivo() {
        return this.activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    // VERIFICAR SI UN TURNO ESTÁ DENTRO DEL HORARIO
    public boolean permiteTurno(LocalTime inicio, LocalTime fin) {

        if (!this.activo || inicio == null || fin == null || this.horaInicio == null || this.horaFin == null || !inicio.isBefore(fin)) {
            return false;
        }

        return !inicio.isBefore(this.horaInicio) && !fin.isAfter(this.horaFin) && Duration.between(inicio, fin).toMinutes() == this.duracionConsultaMinutos;
    }
}
