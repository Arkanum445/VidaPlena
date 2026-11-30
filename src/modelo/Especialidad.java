/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author edgar
 */
public class Especialidad {

    private int idEspecialidad;
    private String nombre;
    private String descripcion;
    private boolean activa;

    public Especialidad() {
        this.activa = true;
    }

    public Especialidad(int idEspecialidad, String nombre, String descripcion, boolean activa) {
        this.setIdEspecialidad(idEspecialidad);
        this.setNombre(nombre);
        this.setDescripcion(descripcion);
        this.setActiva(activa);
    }

    public int getIdEspecialidad() {
        return this.idEspecialidad;
    }

    public void setIdEspecialidad(int idEspecialidad) {

        if (idEspecialidad <= 0) {
            throw new IllegalArgumentException("El ID de la especialidad debe ser mayor que cero.");
        }
        this.idEspecialidad = idEspecialidad;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la especialidad es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String descripcion) {

        if (descripcion == null || descripcion.trim().isEmpty()) {
            this.descripcion = null;
            return;
        }

        this.descripcion = descripcion.trim();
    }

    public boolean isActiva() {
        return this.activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
