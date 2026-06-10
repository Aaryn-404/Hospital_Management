package com.hospital.frontend.model;

public class Farmaceutico extends Usuario {
    private boolean activo;

    public Farmaceutico() {
        super();
        this.activo = true;
    }

    public Farmaceutico(String id, String clave, String nombre) {
        super(id, clave, nombre, "FARMACEUTA");
        this.activo = true;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Farmaceutico{" +
                "id='" + getId() + '\'' +
                ", nombre='" + getNombre() + '\'' +
                ", activo=" + activo +
                '}';
    }
}