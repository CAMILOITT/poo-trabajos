package com.example.recetario.modelo;

public class EquipoCocina {

    private int Id;
    private String Nombre;
    private String Tipo;

    public EquipoCocina(int id, String nombre, String tipo) {
        this.Id = id;
        this.Nombre = nombre;
        this.Tipo = tipo;
    }

    public int getId() {
        return Id;
    }

    public String getNombre() {
        return Nombre;
    }

    public String getTipo() {
        return Tipo;
    }

    public void setId(int id) {
        this.Id = id;
    }

    public void setNombre(String nombre) {
        this.Nombre = nombre;
    }

    public void setTipo(String tipo) {
        this.Tipo = tipo;
    }
}
