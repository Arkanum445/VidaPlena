/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import modelo.Cita;
import modelo.HorarioAtencion;
import modelo.Medico;
import modelo.Paciente;

/**
 *
 * @author edgar
 */
public class CitaControlador {

    public List<LocalTime> obtenerHorasDisponibles(Paciente paciente, Medico medico, LocalDate fecha, List<HorarioAtencion> horarios, List<Cita> citas) {
        if (paciente == null || !paciente.isActivo() || paciente.getIdPaciente() <= 0) {
            throw new IllegalArgumentException("Selecciona un paciente activo.");
        }
        if (medico == null || !medico.isActivo() || medico.getIdMedico() <= 0 || medico.getEspecialidad() == null || !medico.getEspecialidad().isActiva()) {
            throw new IllegalArgumentException("Selecciona un médico con especialidad activa.");
        }
        if (fecha == null || fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Selecciona una fecha de hoy en adelante.");
        }

        TreeSet<LocalTime> libres = new TreeSet<>();

        for (HorarioAtencion horario : horarios) {
            if (!horario.isActivo() || horario.getMedico().getIdMedico() != medico.getIdMedico() || horario.getDiaSemana() != fecha.getDayOfWeek()) {
                continue;
            }

            int duracion = horario.getDuracionConsultaMinutos();
            if (duracion <= 0) {
                continue;
            }

            for (LocalTime inicio = horario.getHoraInicio(); Duration.between(inicio, horario.getHoraFin()).toMinutes() >= duracion; 
                    inicio = inicio.plusMinutes(duracion)) {
                
                LocalDateTime inicioCita = fecha.atTime(inicio);
                if (!inicioCita.isAfter(LocalDateTime.now())) {
                    continue;
                }

                LocalTime fin = inicio.plusMinutes(duracion);
                boolean ocupado = false;

                for (Cita cita : citas) {
                    if (!fecha.equals(cita.getFecha()) || cita.getEstado() == Cita.Estado.CANCELADA) {
                        continue;
                    }

                    boolean mismoMedico = cita.getMedico().getIdMedico() == medico.getIdMedico();
                    boolean mismoPaciente = cita.getPaciente().getIdPaciente() == paciente.getIdPaciente();
                    boolean cruce = inicio.isBefore(cita.obtenerHoraFin()) && cita.getHoraInicio().isBefore(fin);

                    if ((mismoMedico || mismoPaciente) && cruce) {
                        ocupado = true;
                        break;
                    }
                }
                if (!ocupado) {
                    libres.add(inicio);
                }
            }
        }
        return new ArrayList<>(libres);
    }
}
