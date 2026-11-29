package com.example.recetario.modelo;

public class UnidadMedida {

    private int Id;
    private String Codigo;
    private String Nombre;
    private float EquivalenciaGramos;

    public UnidadMedida(int id, String codigo, String nombre, float equivalenciaGramos) {
        this.Id = id;
        this.Codigo = codigo;
        this.Nombre = nombre;
        this.EquivalenciaGramos = equivalenciaGramos;
    }

    public int getId() {
        return Id;
    }

    public String getCodigo() {
        return Codigo;
    }

    public String getNombre() {
        return Nombre;
    }

    public float getEquivalenciaGramos() {
        return EquivalenciaGramos;
    }

    public void setId(int id) {
        this.Id = id;
    }

    public void setCodigo(String codigo) {
        this.Codigo = codigo;
    }

    public void setNombre(String nombre) {
        this.Nombre = nombre;
    }

    public void setEquivalenciaGramos(float equivalenciaGramos) {
        this.EquivalenciaGramos = equivalenciaGramos;
    }

    public float convertirAGramos(float cantidad) {
        return cantidad * EquivalenciaGramos;
    }

    // lo que se muestra en el Spinner
    @Override
    public String toString() {
        return Nombre + " (" + Codigo + ")";
    }
}
