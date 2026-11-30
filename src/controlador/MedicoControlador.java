/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import modelo.Medico;

/**
 *
 * @author edgar
 */
public class MedicoControlador {

    public List<Medico> filtrar(List<Medico> medicos, String criterio, Integer idEspecialidad, Boolean activo) {
        List<Medico> resultado = new ArrayList<>();
        String[] palabras = normalizar(criterio).split("\\s+");

        for (Medico medico : medicos) {
            if (activo != null && medico.isActivo() != activo) {
                continue;
            }
            if (idEspecialidad != null && medico.getEspecialidad().getIdEspecialidad() != idEspecialidad) {
                continue;
            }

            String texto = normalizar(medico.getNombreCompleto() + " " + medico.getNumeroDocumento() + " " + medico.getNumeroColegiatura()
                    + " " + medico.getEspecialidad().getNombre());
            boolean coincide = true;

            for (String palabra : palabras) {
                if (!texto.contains(palabra)) {
                    coincide = false;
                    break;
                }
            }
            if (coincide) {
                resultado.add(medico);
            }
        }
        return resultado;
    }

    public void validarUnicidad(Medico nuevo, List<Medico> medicos) {
        for (Medico existente : medicos) {
            if (nuevo.getIdMedico() > 0 && existente.getIdMedico() == nuevo.getIdMedico()) {
                continue;
            }
            if (existente.getTipoDocumento().equals(nuevo.getTipoDocumento()) && existente.getNumeroDocumento().equals(nuevo.getNumeroDocumento())) {
                throw new IllegalArgumentException("Ya existe un médico con ese documento.");
            }
            if (existente.getNumeroColegiatura().equalsIgnoreCase(nuevo.getNumeroColegiatura())) {
                throw new IllegalArgumentException("La colegiatura ya está registrada.");
            }
        }
    }

    private String normalizar(String texto) {
        String valor = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        return Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }
}
