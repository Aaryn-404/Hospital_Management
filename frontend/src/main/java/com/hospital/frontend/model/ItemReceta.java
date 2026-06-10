package com.hospital.frontend.model;

public class ItemReceta {
    private int id;
    private Medicamento medicamento;
    private int cantidad;
    private String indicaciones;
    private int duracionTratamiento;

    public ItemReceta() {}

    public ItemReceta(Medicamento medicamento, int cantidad, String indicaciones, int duracionTratamiento) {
        this.medicamento = medicamento;
        this.cantidad = cantidad;
        this.indicaciones = indicaciones;
        this.duracionTratamiento = duracionTratamiento;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Medicamento getMedicamento() {
        return medicamento;
    }

    public void setMedicamento(Medicamento medicamento) {
        this.medicamento = medicamento;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public void setIndicaciones(String indicaciones) {
        this.indicaciones = indicaciones;
    }

    public int getDuracionTratamiento() {
        return duracionTratamiento;
    }

    public void setDuracionTratamiento(int duracionTratamiento) {
        this.duracionTratamiento = duracionTratamiento;
    }

    @Override
    public String toString() {
        return "ItemReceta{" +
                "id=" + id +
                ", medicamento=" + (medicamento != null ? medicamento.getNombre() : "null") +
                ", cantidad=" + cantidad +
                ", indicaciones='" + indicaciones + '\'' +
                ", duracionTratamiento=" + duracionTratamiento +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItemReceta that = (ItemReceta) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}