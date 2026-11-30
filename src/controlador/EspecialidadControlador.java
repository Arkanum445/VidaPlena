/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import modelo.Especialidad;

/**
 *
 * @author edgar
 */
public class EspecialidadControlador {

    public List<Especialidad> filtrar(List<Especialidad> especialidades, String criterio, Boolean activa) {
        List<Especialidad> resultado = new ArrayList<>();
        String buscado = normalizar(criterio);

        for (Especialidad especialidad : especialidades) {
            if ((activa == null || especialidad.isActiva() == activa) && normalizar(especialidad.getNombre()).contains(buscado)) {
                resultado.add(especialidad);
            }
        }
        return resultado;
    }

    public void validarNombreUnico(Especialidad nueva, List<Especialidad> especialidades) {
        for (Especialidad existente : especialidades) {
            if (nueva.getIdEspecialidad() > 0 && existente.getIdEspecialidad() == nueva.getIdEspecialidad()) {
                continue;
            }
            if (normalizar(existente.getNombre()).equals(normalizar(nueva.getNombre()))) {
                throw new IllegalArgumentException("La especialidad ya está registrada.");
            }
        }
    }

    private String normalizar(String texto) {
        String valor = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        return Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }
}
