/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.util.List;
import modelo.HorarioAtencion;

/**
 *
 * @author edgar
 */
public class HorarioControlador {

    public void validarSinCruces(HorarioAtencion nuevo, List<HorarioAtencion> horarios) {
        if (nuevo == null || nuevo.getMedico() == null || nuevo.getDiaSemana() == null || nuevo.getHoraInicio() == null || nuevo.getHoraFin() == null) {
            throw new IllegalArgumentException("Completa los datos del horario.");
        }
        if (!nuevo.isActivo()) {
            return;
        }

        for (HorarioAtencion actual : horarios) {
            if (!actual.isActivo()) {
                continue;
            }
            if (nuevo.getIdHorario() > 0 && nuevo.getIdHorario() == actual.getIdHorario()) {
                continue;
            }
            if (nuevo.getMedico().getIdMedico() != actual.getMedico().getIdMedico() || nuevo.getDiaSemana() != actual.getDiaSemana()) {
                continue;
            }
            boolean cruce = nuevo.getHoraInicio().isBefore(actual.getHoraFin()) && actual.getHoraInicio().isBefore(nuevo.getHoraFin());
            if (cruce) {
                throw new IllegalArgumentException("El médico ya tiene un horario que se superpone.");
            }
        }
    }
}
