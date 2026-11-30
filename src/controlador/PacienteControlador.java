/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import modelo.Paciente;

/**
 *
 * @author edgar
 */
public class PacienteControlador {

    public List<Paciente> filtrar(List<Paciente> pacientes, String criterio, Boolean activo) {
        List<Paciente> resultado = new ArrayList<>();
        String[] palabras = normalizar(criterio).split("\\s+");

        for (Paciente paciente : pacientes) {
            if (activo != null && paciente.isActivo() != activo) {
                continue;
            }

            String texto = normalizar(paciente.getNombreCompleto() + " " + paciente.getNumeroDocumento());
            boolean coincide = true;

            for (String palabra : palabras) {
                if (!texto.contains(palabra)) {
                    coincide = false;
                    break;
                }
            }

            if (coincide) {
                resultado.add(paciente);
            }
        }
        return resultado;
    }

    public void validarDocumentoUnico(Paciente nuevo, List<Paciente> pacientes) {
        for (Paciente existente : pacientes) {
            if (existente.getIdPaciente() == nuevo.getIdPaciente() && nuevo.getIdPaciente() > 0) {
                continue;
            }
            if (existente.getTipoDocumento().equals(nuevo.getTipoDocumento()) && existente.getNumeroDocumento().equals(nuevo.getNumeroDocumento())) {
                throw new IllegalArgumentException("Ya existe un paciente con ese documento.");
            }
        }
    }

    private String normalizar(String texto) {
        String valor = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        return Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }
}
