package com.hospital.frontend.model;

import com.hospital.frontend.model.ItemReceta;
import com.hospital.frontend.model.Medico;
import com.hospital.frontend.model.Paciente;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Receta {
    private String id;
    private LocalDate fechaConfeccion;
    private LocalDate fechaRetiro;
    private Medico medico;
    private Paciente paciente;
    private List<ItemReceta> items;
    private String estado;

    public Receta() {
        this.items = new ArrayList<>();
        this.fechaConfeccion = LocalDate.now();
        this.estado = "CONFECCIONADA";
    }

    public Receta(String id, Medico medico, Paciente paciente, LocalDate fechaRetiro) {
        this();
        this.id = id;
        this.medico = medico;
        this.paciente = paciente;
        this.fechaRetiro = fechaRetiro;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getFechaConfeccion() {
        return fechaConfeccion;
    }

    public void setFechaConfeccion(LocalDate fechaConfeccion) {
        this.fechaConfeccion = fechaConfeccion;
    }

    public LocalDate getFechaRetiro() {
        return fechaRetiro;
    }

    public void setFechaRetiro(LocalDate fechaRetiro) {
        this.fechaRetiro = fechaRetiro;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public List<ItemReceta> getItems() {
        return items;
    }

    public void setItems(List<ItemReceta> items) {
        this.items = items;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void agregarItem(ItemReceta item) {
        if (items == null) {
            items = new ArrayList<>();
        }
        items.add(item);
    }

    public void eliminarItem(int index) {
        if (items != null && index >= 0 && index < items.size()) {
            items.remove(index);
        }
    }

    public void eliminarItem(ItemReceta item) {
        if (items != null) {
            items.remove(item);
        }
    }

    public int getCantidadItems() {
        return items != null ? items.size() : 0;
    }

    public boolean tieneItems() {
        return items != null && !items.isEmpty();
    }

    public void limpiarItems() {
        if (items != null) {
            items.clear();
        }
    }

    @Override
    public String toString() {
        return "Receta{" +
                "id='" + id + '\'' +
                ", fechaConfeccion=" + fechaConfeccion +
                ", fechaRetiro=" + fechaRetiro +
                ", medico=" + (medico != null ? medico.getNombre() : "null") +
                ", paciente=" + (paciente != null ? paciente.getNombre() : "null") +
                ", items=" + (items != null ? items.size() : 0) +
                ", estado='" + estado + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Receta receta = (Receta) o;
        return id != null && id.equals(receta.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}