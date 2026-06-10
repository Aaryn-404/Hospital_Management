package com.hospital.frontend.model;

public class Medico extends Usuario {
    private String especialidad;

    public Medico() {
        super();
    }

    public Medico(String id, String clave, String nombre, String especialidad) {
        super(id, clave, nombre, "MEDICO");
        this.especialidad = especialidad;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    @Override
    public String toString() {
        return "Medico{" +
                "id='" + getId() + '\'' +
                ", nombre='" + getNombre() + '\'' +
                ", especialidad='" + especialidad + '\'' +
                '}';
    }
}
